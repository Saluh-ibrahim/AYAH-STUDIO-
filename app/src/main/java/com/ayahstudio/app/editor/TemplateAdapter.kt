package com.ayahstudio.app.editor

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.TextView
import com.ayahstudio.app.data.VideoTemplate

/**

* محول عرض قوالب AYAH STUDIO
  */
  class TemplateAdapter(
  private val context: Context,
  private var templates: List<VideoTemplate>,
  private val onTemplateSelected: (VideoTemplate) -> Unit
  ) : BaseAdapter() {
  
  override fun getCount(): Int {
  return templates.size
  }
  
  override fun getItem(position: Int): VideoTemplate {
  return templates[position]
  }
  
  override fun getItemId(position: Int): Long {
  return templates[position].id.hashCode().toLong()
  }
  
  override fun getView(
  position: Int,
  convertView: View?,
  parent: ViewGroup
  ): View {
  
   val template = getItem(position)

 val container = convertView as? LinearLayout
     ?: createItemView()

 val nameView = container.getChildAt(0) as TextView
 val categoryView = container.getChildAt(1) as TextView
 val descriptionView = container.getChildAt(2) as TextView

 nameView.text = template.name
 categoryView.text = template.category.titleArabic
 descriptionView.text = template.description

 container.setOnClickListener {
     onTemplateSelected(template)
 }

 return container
  
  }
  
  /**
  
  * إنشاء بطاقة القالب
    */
    private fun createItemView(): LinearLayout {
    
    val density = context.resources.displayMetrics.density
    
    fun dp(value: Int): Int {
    return (value * density).toInt()
    }
    
    val container = LinearLayout(context).apply {
    
     orientation = LinearLayout.VERTICAL

 gravity = Gravity.CENTER_VERTICAL

 setPadding(
     dp(16),
     dp(14),
     dp(16),
     dp(14)
 )

 setBackgroundColor(
     Color.rgb(24, 39, 32)
 )

 layoutParams = ViewGroup.LayoutParams(
     ViewGroup.LayoutParams.MATCH_PARENT,
     ViewGroup.LayoutParams.WRAP_CONTENT
 )
    
    }
    
    val nameView = TextView(context).apply {
    
     textSize = 17f

 setTextColor(
     Color.rgb(214, 182, 106)
 )

 typeface = Typeface.DEFAULT_BOLD
    
    }
    
    val categoryView = TextView(context).apply {
    
     textSize = 12f

 setTextColor(
     Color.rgb(190, 190, 170)
 )

 setPadding(0, dp(5), 0, 0)
    
    }
    
    val descriptionView = TextView(context).apply {
    
     textSize = 13f

 setTextColor(
     Color.rgb(230, 230, 220)
 )

 setPadding(0, dp(7), 0, 0)

 maxLines = 2
    
    }
    
    container.addView(nameView)
    container.addView(categoryView)
    container.addView(descriptionView)
    
    return container
    }
  
  /**
  
  * تحديث قائمة القوالب
    */
    fun updateTemplates(newTemplates: List<VideoTemplate>) {
    
    templates = newTemplates
    
    notifyDataSetChanged()
    }
    }
