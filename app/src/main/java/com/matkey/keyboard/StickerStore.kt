package com.matkey.keyboard
import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID
object StickerStore {
 fun dir(c:Context)=File(c.filesDir,"stickers").apply{mkdirs()}
 fun all(c:Context)=dir(c).listFiles()?.filter{it.isFile && it.length() in 1..(12L*1024*1024)}?.sortedByDescending{it.lastModified()}?: emptyList()
 fun import(c:Context,u:Uri):File {
  val mime=c.contentResolver.getType(u)?:"image/png"; require(mime.startsWith("image/"))
  val ext=when(mime){"image/gif"->".gif";"image/webp"->".webp";"image/jpeg"->".jpg";else->".png"}
  val f=File(dir(c),UUID.randomUUID().toString()+ext); var size=0L
  c.contentResolver.openInputStream(u).use{input->requireNotNull(input);f.outputStream().use{out->val b=ByteArray(8192);while(true){val n=input.read(b);if(n<0)break;size+=n;require(size<=12L*1024*1024);out.write(b,0,n)}}}
  if(size==0L){f.delete();error("empty")};return f
 }
 fun uri(c:Context,f:File)=Uri.parse("content://${c.packageName}.stickers/${f.name}")
}
