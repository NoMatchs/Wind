.386
.model flat, stdcall
option casemap :none

include D:\A_Tool\masm32\include\windows.inc
include D:\A_Tool\masm32\include\user32.inc
include D:\A_Tool\masm32\include\kernel32.inc
includelib D:\A_Tool\masm32\lib\user32.lib
includelib D:\A_Tool\masm32\lib\kernel32.lib

.data
    szText db "第一个练习", 0
    szText db "MASM", 0

.code
start:
    invoke MessageBox, NULL, offset szText,offset szText, MB_OK
    invoke ExitProcess, 0
end start