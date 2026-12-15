// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.ime
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.MotionEvent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.inputmethod.EditorInfo
import io.github.khemraj73coder.translitkeyboard.core.Transliterator
class NepaliInputMethodService:InputMethodService(){
 private val raw=StringBuilder()
 private var password=false
 override fun onStartInput(attribute:EditorInfo?,restarting:Boolean){super.onStartInput(attribute,restarting);raw.clear();val v=attribute?.inputType?.and(0x000000f0);password=v==0x80||v==0x90||v==0xe0}
 override fun onCreateInputView():View=CanvasKeys(this){key->
  val ic=currentInputConnection?:return@CanvasKeys
  if(password){if(key=="⌫")ic.deleteSurroundingText(1,0) else if(key=="space")ic.commitText(" ",1) else ic.commitText(key,1)}
  else when(key){
   "⌫"->{if(raw.isNotEmpty()){raw.deleteCharAt(raw.lastIndex);if(raw.isEmpty())ic.finishComposingText()else ic.setComposingText(Transliterator.translit(raw.toString()),1)}else ic.deleteSurroundingText(1,0)}
   "space","↵"->{if(raw.isNotEmpty()){ic.commitText(Transliterator.translit(raw.toString()),1);raw.clear()};ic.finishComposingText();if(key=="space")ic.commitText(" ",1)else ic.performEditorAction(currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)?:EditorInfo.IME_ACTION_NONE)}
   else->{raw.append(key);ic.setComposingText(Transliterator.translit(raw.toString()),1)}
  }
 }
 override fun onFinishInput(){currentInputConnection?.finishComposingText();raw.clear();super.onFinishInput()}
}
private class CanvasKeys(ctx:android.content.Context,val press:(String)->Unit):View(ctx){
 private val p=Paint(3);private val rows=listOf("qwertyuiop","asdfghjkl","zxcvbnm")
 private companion object { val SPECIAL_KEYS=arrayOf("⌫","space","↵") }
 override fun onDraw(c:Canvas){
  c.drawColor(Color.rgb(232,235,241));val h=height/4f
  p.textSize=28f
  rows.forEachIndexed{r,s->val w=width/s.length.toFloat();s.forEachIndexed{i,ch->
   p.color=Color.WHITE;c.drawRoundRect(i*w+3,r*h+4,(i+1)*w-3,(r+1)*h-5,10f,10f,p)
   p.color=Color.DKGRAY;val label=ch.toString();c.drawText(label,i*w+w/2-p.measureText(label)/2,r*h+h/2+10,p)
  }}
  val w=width/3f
  p.textSize=20f
  SPECIAL_KEYS.forEachIndexed{i,label->p.color=Color.WHITE;c.drawRoundRect(i*w+3,3*h+4,(i+1)*w-3,height.toFloat()-4f,10f,10f,p);p.color=Color.DKGRAY;c.drawText(label,i*w+w/2-p.measureText(label)/2,3*h+(height-3*h)/2+7,p)}
 }
 override fun onTouchEvent(e:MotionEvent):Boolean{if(e.action==MotionEvent.ACTION_UP){val h=height/4f;if(e.y>=3*h){val i=(e.x/(width/3f)).toInt().coerceIn(0,2);press(SPECIAL_KEYS[i])}else{val r=(e.y/h).toInt().coerceIn(0,2);val s=rows[r];val i=(e.x/width*s.length).toInt().coerceIn(0,s.lastIndex);press(s[i].toString())}};return true}
}
