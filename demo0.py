import cupy as cp

# 这就是纯正的 C++ CUDA 代码，和你去 GitHub 上看到的一模一样
code = r"""
extern "C" __global__
void multiply(const float* a, const float* b, float* c, int n) {
    int tid = blockDim.x * blockIdx.x + threadIdx.x;
    if (tid < n) {
        c[tid] = a[tid] * b[tid];
    }
}
"""

# 用 CuPy 编译这段代码
mod = cp.RawModule(code=code)
multiply_kernel = mod.get_function("multiply")

n = 1000
a = cp.arange(n, dtype=cp.float32)
b = cp.arange(n, dtype=cp.float32)
c = cp.zeros(n, dtype=cp.float32)

# 启动 Kernel：1 个 block，1000 个线程
multiply_kernel((1,), (n,), (a, b, c, n))

print("GPU 计算结果前 5 个:", c[:5])
