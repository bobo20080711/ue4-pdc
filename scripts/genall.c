#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <fcntl.h>
#include <unistd.h>
int main(int argc,char**argv){
  int fd=open(argv[1],O_RDONLY); off_t off=0x7fc9e60; size_t size=0x13febfa8;
  unsigned char*buf=malloc(size);
  if(pread(fd,buf,size,off)!=(ssize_t)size)return 4;
  int per=500,batch=0,inb=0; FILE*f=NULL; char path[128];
  for(size_t i=0;i+4<=size;i+=4){
    uint32_t w=*(uint32_t*)(buf+i);
    if((w&0xffc003ff)==0xa90003fd){
      if(!f||inb>=per){ if(f)fclose(f); snprintf(path,sizeof(path),"batch_%04d.r2",batch++); f=fopen(path,"w"); inb=0; fprintf(f,"e scr.color=0\n"); }
      uint64_t a=off+i; fprintf(f,"s 0x%lx\naf\npdc\nprint ==== 0x%lx ====\n",a,a); inb++;
    }
  }
  if(f)fclose(f); printf("batches=%d\n",batch); return 0;
}
