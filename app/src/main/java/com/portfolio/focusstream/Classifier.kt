package com.portfolio.focusstream
object Classifier {
 fun category(title:String, text:String):String {
  val input=(title+" "+text).lowercase()
  return when {
   listOf("urgent","security alert","failed","verification","emergency").any{input.contains(it)} -> "Priority"
   listOf("meeting","calendar","reminder","appointment","deadline").any{input.contains(it)} -> "Planning"
   listOf("order","delivery","shipment","receipt").any{input.contains(it)} -> "Updates"
   listOf("offer","deal","discount","sale","promotion").any{input.contains(it)} -> "Promotions"
   else -> "General"
  }
 }
}
