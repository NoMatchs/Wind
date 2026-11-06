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
	freq    = flag.Float64("freq", 0.05, "色相变化频率，越大颜色变化越快")
	spread  = flag.Float64("spread", 0.5, "每行之间色相偏移量，让多行颜色错开")
	force   = flag.Bool("force", false, "强制输出彩色（默认自动检测终端）")
	mode    = flag.String("mode", "truecolor", "颜色模式：truecolor / 256 / 16")
	useBg   = flag.Bool("bg", false, "使用背景色模式（文字变黑，背景变彩色）")
	version = flag.Bool("version", false, "显示版本号")
)

const appVersion = "1.1.0"

func main() {
	flag.Parse()

	if *version {
		fmt.Println("gololcat", appVersion)
		return
	}

	useColor := *force || isTerminal()
	files := flag.Args()

	// 全局的色相偏移，保证多行甚至多文件之间颜色不重复
	offset := 0.0

	// 如果没有文件参数，则读取标准输入 (stdin)
	if len(files) == 0 {
		scanner := bufio.NewScanner(os.Stdin)
		for scanner.Scan() {
			colored, newOffset := rainbow(scanner.Text(), offset, useColor)
			fmt.Println(colored)
			offset = newOffset + *spread
		}
		return
	}

	// 如果有文件参数，遍历读取
	for _, file := range files {
		lines, err := readLines(file)
		if err != nil {
			fmt.Fprintf(os.Stderr, "无法读取文件 %s: %v\n", file, err)
			continue
		}
		for _, line := range lines {
			colored, newOffset := rainbow(line, offset, useColor)
			fmt.Println(colored)
			offset = newOffset + *spread
		}
	}
}

// rainbow 处理单行文本，根据 offset 生成渐变色
func rainbow(line string, offset float64, useColor bool) (string, float64) {
	if !useColor {
		return line, offset
	}

	var sb strings.Builder

	// 如果是背景色模式，先强制把文字颜色设为黑色
	if *useBg {
		sb.WriteString("\x1b[30m")
	}

	for _, ch := range line {
		h := math.Mod(offset*360, 360)
		r, g, b := hsvToRgb(h, 1.0, 1.0)
		sb.WriteString(colorCode(r, g, b))
		sb.WriteRune(ch)
		offset += *freq
	}

	// 重置所有颜色属性
	sb.WriteString("\x1b[0m")
	return sb.String(), offset
}

// colorCode 根据当前模式返回 ANSI 码（处理前景/背景）
func colorCode(r, g, b int) string {
	prefix := "38" // 默认前景色
	if *useBg {
		prefix = "48" // 背景色模式
	}

	switch *mode {
	case "16":
		// 简单映射到 16 色
		return fmt.Sprintf("\x1b[%dm", 30+basicColor(r, g, b))
	case "256":
		ri, gi, bi := r*5/255, g*5/255, b*5/255
		code := 16 + 36*ri + 6*gi + bi
		return fmt.Sprintf("\x1b[%s;5;%dm", prefix, code)
	default: // truecolor
		return fmt.Sprintf("\x1b[%s;2;%d;%d;%dm", prefix, r, g, b)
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

// isTerminal 判断当前是否在终端里运行
func isTerminal() bool {
	fi, err := os.Stdout.Stat()
	if err != nil {
		return false
	}
	return (fi.Mode() & os.ModeCharDevice) != 0
}

// basicColor 把 RGB 粗略映射到 8 种基础前景色
func basicColor(r, g, b int) int {
	if r > 128 && g > 128 && b > 128 {
		return 7
	}
	idx := 0
	if r > g && r > b {
		idx = 1
	} else if g > r && g > b {
		idx = 2
	} else if b > r && b > g {
		idx = 4
	} else if r > 128 && g > 128 {
		idx = 3
	} else if r > 128 && b > 128 {
		idx = 5
	} else if g > 128 && b > 128 {
		idx = 6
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