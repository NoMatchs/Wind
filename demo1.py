import os

# 项目根目录
project_name = "cupy-cuda-kernel-optimization"
os.makedirs(project_name, exist_ok=True)
os.chdir(project_name)

# 1. 创建文件夹结构
folders = ["01_cupy_basics", "02_cuda_kernels", "03_image_filter"]
for folder in folders:
    os.makedirs(folder, exist_ok=True)

# 2. 生成 README.md
readme_content = """# GPU Matrix Multiplication & Kernel Optimization Benchmark

本项目记录了基于 CuPy 和 NVRTC 进行 GPU 科学计算性能优化的完整实践，重点对比了高层 API 调用与手写底层 CUDA Kernel 的性能差异。

## 🖥️ 实验环境
- **硬件**: NVIDIA GeForce RTX 4060 Laptop GPU
- **软件**: Windows, CUDA Toolkit 12.6, CuPy 14.2, Python
- **测试规模**: 矩阵乘法 (2048x2048, float32)

## 🚀 核心实验数据与结论

### 1. 异步执行与并发边界测试 (Stream)
- 在 1500x1500 float32 矩阵乘法中，利用双流（Stream）并发较串行实现约 **45 倍**加速。
- 在 4000x4000 float64 场景下，验证因 GPU 算力饱和导致并发无收益，明确了 Stream 并发的适用边界。

### 2. 图像滤波与 Kernel 融合 (Fuse)
- **显存开销**：基于 `cupyx.scipy.ndimage.gaussian_filter` 验证了 float32 较 float64 有约 **2.4 倍**的性能提升。
- **Kernel 融合**：利用 `@cp.fuse()` 消除中间数组显存读写，实测 GPU 耗时从 1.8 ms 降至 0.27 ms（**6.8 倍**加速）。

### 3. 手写 C++ CUDA Kernel 优化 (RawKernel)
通过 CuPy 的 `RawModule` 直接注入 C++ CUDA 代码，绕过繁琐的本地 MSVC 编译环境配置。
- **Naive Baseline (未优化)**: 22.8 ms。每个线程计算一个元素，存在大量全局内存读取。
- **Shared Memory Tiled (分块优化)**: 16.3 ms。引入 `__shared__` 和 `__syncthreads()`，减少了全局访存。
- **官方 cuBLAS 库 (`cp.dot`)**: ~2 ms。

**技术反思**：
手写 Kernel 虽然实现了逻辑正确（误差 0.00000），但由于未使用寄存器分块和向量化读取，在 2048 规模下依然受限于显存带宽（Memory Bound）。这让我深刻理解了 NVIDIA 官方库底层优化的含金量。

## 🛠️ 如何运行
确保已安装带有 CUDA 支持的 CuPy (`pip install cupy-cuda12x`)，在对应目录下直接运行 Python 脚本即可。
"""
with open("README.md", "w", encoding="utf-8") as f:
    f.write(readme_content)

# 3. 生成 requirements.txt
with open("requirements.txt", "w", encoding="utf-8") as f:
    f.write("cupy-cuda12x\n")

# 4. 生成 01_cupy_basics/stream_benchmark.py
stream_code = """import cupy as cp
import time
from cupyx.profiler import benchmark

def main():
    a = cp.random.rand(1500, 1500, dtype=cp.float32)
    b = cp.random.rand(1500, 1500, dtype=cp.float32)
    c = cp.random.rand(1500, 1500, dtype=cp.float32)
    d = cp.random.rand(1500, 1500, dtype=cp.float32)

    s1, s2 = cp.cuda.Stream(), cp.cuda.Stream()
    start = cp.cuda.Event(); end = cp.cuda.Event()

    start.record()
    with s1: r1 = cp.dot(a, b)
    with s2: r2 = cp.dot(c, d)
    end.record()
    end.synchronize()

    print(f"双流并发 GPU 耗时: {cp.cuda.get_elapsed_time(start, end):.3f} ms")

if __name__ == "__main__":
    main()
"""
with open("01_cupy_basics/stream_benchmark.py", "w", encoding="utf-8") as f:
    f.write(stream_code)

# 5. 生成 01_cupy_basics/fuse_benchmark.py
fuse_code = """import cupy as cp
from cupyx.profiler import benchmark

def unfused(x, y):
    return cp.sqrt(cp.exp(x) + cp.sin(y)) * cp.tanh(x - y)

@cp.fuse()
def fused(x, y):
    return cp.sqrt(cp.exp(x) + cp.sin(y)) * cp.tanh(x - y)

def main():
    x = cp.random.rand(2048, 2048, dtype=cp.float32)
    y = cp.random.rand(2048, 2048, dtype=cp.float32)
    
    print("Unfused:", benchmark(unfused, (x, y), n_repeat=50, n_warmup=10))
    print("Fused:  ", benchmark(fused, (x, y), n_repeat=50, n_warmup=10))

if __name__ == "__main__":
    main()
"""
with open("01_cupy_basics/fuse_benchmark.py", "w", encoding="utf-8") as f:
    f.write(fuse_code)

# 6. 生成 02_cuda_kernels/naive_mmul.py
naive_code = """import cupy as cp
import numpy as np
from cupyx.profiler import benchmark

naive_code = r'''
extern "C" __global__
void mmul(const float* A, const float* B, float* C, int N) {
    int row = blockIdx.y * blockDim.y + threadIdx.y;
    int col = blockIdx.x * blockDim.x + threadIdx.x;
    if (row < N && col < N) {
        float sum = 0.0f;
        for (int i = 0; i < N; ++i) {
            sum += A[row * N + i] * B[i * N + col];
        }
        C[row * N + col] = sum;
    }
}
'''

def main():
    mod = cp.RawModule(code=naive_code)
    mmul_kernel = mod.get_function('mmul')

    N = 2048
    a_gpu = cp.random.rand(N, N, dtype=cp.float32)
    b_gpu = cp.random.rand(N, N, dtype=cp.float32)
    c_gpu = cp.zeros((N, N), dtype=cp.float32)

    block_size = (16, 16)
    grid_size = (N // 16, N // 16)

    def run_mmul(a, b, c):
        mmul_kernel(grid_size, block_size, (a, b, c, N))
        return c

    _ = run_mmul(a_gpu, b_gpu, c_gpu)
    cp.cuda.Stream.null.synchronize()
    
    result = benchmark(run_mmul, (a_gpu, b_gpu, c_gpu), n_repeat=10, n_warmup=2)
    print("Naive Kernel 耗时:", result)

if __name__ == "__main__":
    main()
"""
with open("02_cuda_kernels/naive_mmul.py", "w", encoding="utf-8") as f:
    f.write(naive_code)

# 7. 生成 02_cuda_kernels/tiled_mmul.py
tiled_code = """import cupy as cp
import numpy as np
from cupyx.profiler import benchmark

tiled_kernel_code = r'''
#define BLOCK_SIZE 16

extern "C" __global__
void mmul_tiled_opt(const float* A, const float* B, float* C, int N) {
    __shared__ float As[BLOCK_SIZE][BLOCK_SIZE];
    __shared__ float Bs[BLOCK_SIZE][BLOCK_SIZE + 1]; 

    int tx = threadIdx.x;
    int ty = threadIdx.y;
    int row = blockIdx.y * BLOCK_SIZE + ty;
    int col = blockIdx.x * BLOCK_SIZE + tx;

    float sum = 0.0f;

    for (int m = 0; m < N / BLOCK_SIZE; ++m) {
        As[ty][tx] = A[row * N + m * BLOCK_SIZE + tx];
        Bs[ty][tx] = B[(m * BLOCK_SIZE + ty) * N + col];
        __syncthreads();

        for (int k = 0; k < BLOCK_SIZE; ++k) {
            sum += As[ty][k] * Bs[k][tx];
        }
        __syncthreads();
    }
    C[row * N + col] = sum;
}
'''

def main():
    mod = cp.RawModule(code=tiled_kernel_code)
    mmul_tiled_opt = mod.get_function('mmul_tiled_opt')

    N = 2048
    a_gpu = cp.random.rand(N, N, dtype=cp.float32)
    b_gpu = cp.random.rand(N, N, dtype=cp.float32)
    c_gpu = cp.zeros((N, N), dtype=cp.float32)

    block_size = (16, 16)
    grid_size = (N // 16, N // 16)

    def run_opt(a, b, c):
        mmul_tiled_opt(grid_size, block_size, (a, b, c, N))
        return c

    _ = run_opt(a_gpu, b_gpu, c_gpu)
    cp.cuda.Stream.null.synchronize()
    
    expected = cp.dot(a_gpu, b_gpu)
    print(f"误差: {cp.max(cp.abs(c_gpu - expected)):.5f}")
    
    result = benchmark(run_opt, (a_gpu, b_gpu, c_gpu), n_repeat=10, n_warmup=2)
    print("Tiled Kernel 耗时:", result)

if __name__ == "__main__":
    main()
"""
with open("02_cuda_kernels/tiled_mmul.py", "w", encoding="utf-8") as f:
    f.write(tiled_code)

# 8. 生成 03_image_filter/gaussian_benchmark.py
gaussian_code = """import numpy as np
import cupy as cp
import cupyx.scipy.ndimage as cndi
import scipy.ndimage as ndi
from cupyx.profiler import benchmark

def main():
    img_cpu = np.random.rand(2048, 2048).astype(np.float32)
    img_gpu = cp.asarray(img_cpu)
    sigma = 3.0

    def cpu_filter(img): return ndi.gaussian_filter(img, sigma=sigma)
    def gpu_filter(img): return cndi.gaussian_filter(img, sigma=sigma)

    print("CPU (SciPy): ", benchmark(cpu_filter, (img_cpu,), n_repeat=20, n_warmup=5))
    print("GPU (仅计算):", benchmark(gpu_filter, (img_gpu,), n_repeat=20, n_warmup=5))

if __name__ == "__main__":
    main()
"""
with open("03_image_filter/gaussian_benchmark.py", "w", encoding="utf-8") as f:
    f.write(gaussian_code)

print(f"✅ 项目文件夹 [{project_name}] 已生成完毕！")
print("👉 下一步：打开这个文件夹，直接在 GitHub 网页端拖拽上传即可。")
