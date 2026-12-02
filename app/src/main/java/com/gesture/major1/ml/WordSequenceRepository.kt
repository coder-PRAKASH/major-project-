package com.gesture.major1.ml
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class WordSequence(val label:String,val frames:List<List<Float>>,val timestamp:Long=System.currentTimeMillis())
class WordSequenceRepository(private val context:Context){
 private val gson=Gson(); private val file get()=File(context.filesDir,"isl_word_sequences.json")
 fun load(): List<WordSequence> = try {
  if (!file.exists()) {
    emptyList()
  } else {
    gson.fromJson(
      file.readText(),
      object : TypeToken<List<WordSequence>>() {}.type
    ) ?: emptyList()
  }
} catch (_: Exception) {
  emptyList()
}
 fun save(label:String,frames:List<FloatArray>){val all=load().toMutableList();all.add(WordSequence(label.uppercase(),frames.map{it.toList()}));file.writeText(gson.toJson(all))}
 fun count()=load().size
}
