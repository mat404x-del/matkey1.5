package com.matkey.keyboard
import android.content.*
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
class StickerProvider:ContentProvider(){
 override fun onCreate()=true
 private fun file(u:Uri):File?{val n=u.lastPathSegment?:return null;if(n.contains("..")||n.contains('/'))return null;val d=File(context!!.filesDir,"stickers");return File(d,n).takeIf{it.isFile&&it.canonicalPath.startsWith(d.canonicalPath+File.separator)}}
 override fun getType(u:Uri)=when(u.lastPathSegment?.substringAfterLast('.')?.lowercase()){"gif"->"image/gif";"webp"->"image/webp";"jpg","jpeg"->"image/jpeg";else->"image/png"}
 override fun openFile(u:Uri,mode:String):ParcelFileDescriptor{require(mode=="r");return ParcelFileDescriptor.open(file(u)?:throw java.io.FileNotFoundException(),ParcelFileDescriptor.MODE_READ_ONLY)}
 override fun query(u:Uri,p:Array<out String>?,s:String?,a:Array<out String>?,o:String?):Cursor?{val f=file(u)?:return null;val cols=p?:arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE);return MatrixCursor(cols).apply{addRow(cols.map{if(it==OpenableColumns.DISPLAY_NAME)f.name else if(it==OpenableColumns.SIZE)f.length() else null})}}
 override fun insert(u:Uri,v:ContentValues?):Uri?=null
 override fun delete(u:Uri,s:String?,a:Array<out String>?)=0
 override fun update(u:Uri,v:ContentValues?,s:String?,a:Array<out String>?)=0
}
