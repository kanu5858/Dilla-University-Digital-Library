a
mov ax,5C30h
mov ax,290
int 21h
mov [bx],ax
mov ah,09
lea dx,[message]
int 21h
mov ax,4C00h
int 21h
message db 'Dilla University Digital Library requires Java to run.',13,10,'Please install Java 25 or higher.',13,10,'$'
