package main

import (
	"bufio"
	"flag"
	"fmt"
	"math"
	"os"
	"strings"
)

var (
	freq   = flag.Float64("freq", 0.05, "色相变化频率，越大颜色变化越快")
	spread = flag.Float64("spread", 3.0, "每行之间色相偏移量，让多行颜色错开")
	force  = flag.Bool("force", false, "强制输出彩色（默认自动检测终端）")
	mode   = flag.String("mode", "truecolor", "颜色模式：truecolor / 256 / 16")
	version = flag.Bool("version", false, "显示版本号")
)

const appVersion = "1.0.0"

func main() {
	flag.Parse()

	if *version {
		fmt.Println("gololcat", appVersion)
		return
	}

	// 判断是否应该输出颜色：-force 或者终端支持颜色
	useColor := *force || isTerminal()

	// 收集要处理的输入：文件参数优先，没有文件则读 stdin
	files := flag.Args()
	if len(files) == 0 {
		offset := 0.0
		scanner := bufio.NewScanner(os.Stdin)
		for scanner.Scan() {
			colored, newOffset := rainbow(scanner.Text(), offset, useColor, *mode)
			fmt.Println(colored)
			offset = newOffset + *spread
		}
		if err := scanner.Err(); err != nil {
			fmt.Fprintln(os.Stderr, "读取输入出错:", err)
		}
		return
	}

	offset := 0.0
	for _, file := range files {
		lines, err := readLines(file)
		if err != nil {
			fmt.Fprintf(os.Stderr, "无法读取文件 %s: %v\n", file, err)
			continue
		}
		for _, line := range lines {
			colored, newOffset := rainbow(line, offset, useColor, *mode)
			fmt.Println(colored)
			offset = newOffset + *spread
		}
	}
}

// readLines 读取文件所有行
func readLines(path string) ([]string, error) {
	f, err := os.Open(path)
	if err != nil {
		return nil, err
	}
	defer f.Close()

	var lines []string
	scanner := bufio.NewScanner(f)
	for scanner.Scan() {
		lines = append(lines, scanner.Text())
	}
	return lines, scanner.Err()
}

// isTerminal 简单判断当前是否在终端里运行（非重定向）
func isTerminal() bool {
	fi, err := os.Stdout.Stat()
	if err != nil {
		return false
	}
	return (fi.Mode() & os.ModeCharDevice) != 0
}

// rainbow 给一行文本上色
func rainbow(line string, offset float64, useColor bool, mode string) (string, float64) {
	if !useColor {
		return line, offset
	}

	var sb strings.Builder
	for _, ch := range line {
		h := math.Mod(offset*360, 360)
		r, g, b := hsvToRgb(h, 1.0, 1.0)
		sb.WriteString(colorCode(r, g, b, mode))
		sb.WriteRune(ch)
		offset += *freq
	}
	sb.WriteString("\x1b[0m")
	return sb.String(), offset
}

// colorCode 根据模式返回对应的 ANSI 转义码
func colorCode(r, g, b int, mode string) string {
	switch mode {
	case "16":
		// 简单映射到 16 色，按亮度取最接近的基础色
		return fmt.Sprintf("\x1b[%dm", 30+basicColor(r, g, b))
	case "256":
		// 映射到 256 色：6x6x6 色立方 + 灰度
		ri, gi, bi := r*5/255, g*5/255, b*5/255
		code := 16 + 36*ri + 6*gi + bi
		return fmt.Sprintf("\x1b[38;5;%dm", code)
	default:
		return fmt.Sprintf("\x1b[38;2;%d;%d;%dm", r, g, b)
	}
}

// basicColor 把 RGB 粗略映射到 8 种基础前景色（0-7）
func basicColor(r, g, b int) int {
	if r > 128 && g > 128 && b > 128 {
		return 7 // 白
	}
	idx := 0
	if r > g && r > b {
		idx = 1 // 红
	} else if g > r && g > b {
		idx = 2 // 绿
	} else if b > r && b > g {
		idx = 4 // 蓝
	} else if r > 128 && g > 128 {
		idx = 3 // 黄
	} else if r > 128 && b > 128 {
		idx = 5 // 品红
	} else if g > 128 && b > 128 {
		idx = 6 // 青
	}
	return idx
}

// hsvToRgb 把色相(0-360)、饱和度、亮度转成 RGB
func hsvToRgb(h, s, v float64) (int, int, int) {
	c := v * s
	x := c * (1 - math.Abs(math.Mod(h/60.0, 2)-1))
	m := v - c

	var r, g, b float64
	switch {
	case h >= 0 && h < 60:
		r, g, b = c, x, 0
	case h >= 60 && h < 120:
		r, g, b = x, c, 0
	case h >= 120 && h < 180:
		r, g, b = 0, c, x
	case h >= 180 && h < 240:
		r, g, b = 0, x, c
	case h >= 240 && h < 300:
		r, g, b = x, 0, c
	default:
		r, g, b = c, 0, x
	}

	return int((r + m) * 255), int((g + m) * 255), int((b + m) * 255)
}