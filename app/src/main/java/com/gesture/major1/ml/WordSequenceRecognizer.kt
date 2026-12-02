package com.gesture.major1.ml
import kotlin.math.sqrt
class WordSequenceRecognizer(private val repository:WordSequenceRepository){
 data class Result(val label:String,val confidence:Int)
 fun predict(query:List<FloatArray>):Result?{
  if(query.size<12)return null; val templates=repository.load(); if(templates.isEmpty())return null
  var bestLabel:String?=null; var best=Float.MAX_VALUE
  for(t in templates){val s=dtw(query,t.frames);if(s<best){best=s;bestLabel=t.label}}
  val label=bestLabel?:return null
  val confidence=((1f/(1f+best*8f))*100f).toInt().coerceIn(0,100)
  return Result(label,confidence)
 }
 private fun dtw(a:List<FloatArray>,b:List<List<Float>>):Float{
  val prev=FloatArray(b.size+1){Float.POSITIVE_INFINITY};val cur=FloatArray(b.size+1){Float.POSITIVE_INFINITY};prev[0]=0f
  for(i in 1..a.size){for(j in 1..b.size){val c=distance(a[i-1],b[j-1]);cur[j]=c+minOf(prev[j],cur[j-1],prev[j-1])};for(j in cur.indices)prev[j]=cur[j];java.util.Arrays.fill(cur,Float.POSITIVE_INFINITY)}
  return prev[b.size]/(a.size+b.size).toFloat()
 }
 private fun distance(a:FloatArray,b:List<Float>):Float{var sum=0.0;val n=minOf(a.size,b.size);for(i in 0 until n){val d=a[i]-b[i];sum+=d*d};return sqrt(sum/n.coerceAtLeast(1)).toFloat()}
}
