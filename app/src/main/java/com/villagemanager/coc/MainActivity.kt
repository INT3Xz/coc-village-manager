package com.villagemanager.coc

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("coc_manager", MODE_PRIVATE) }
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private var village = "Home Village"
    private val bg = Color.rgb(18, 22, 29)
    private val panel = Color.rgb(32, 39, 49)
    private val accent = Color.rgb(93, 180, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(180, 190, 205)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun base(): LinearLayout {
        val l = LinearLayout(this); l.orientation = LinearLayout.VERTICAL; l.setPadding(dp(16),dp(16),dp(16),dp(16)); l.setBackgroundColor(bg); return l
    }
    private fun text(s: String, size: Float=16f, color: Int=white): TextView {
        val t=TextView(this); t.text=s; t.textSize=size; t.setTextColor(color); t.setPadding(0,dp(6),0,dp(6)); return t
    }
    private fun button(s: String, action: ()->Unit): Button {
        val b=Button(this); b.text=s; b.setTextColor(white); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel)); b.setOnClickListener{action()}; return b
    }
    private fun card(title: String): LinearLayout {
        val c=LinearLayout(this); c.orientation=LinearLayout.VERTICAL; c.setPadding(dp(12),dp(10),dp(12),dp(10)); c.setBackgroundColor(panel)
        c.addView(text(title,18f,accent)); return c
    }
    private fun edit(hint:String, type:Int=InputType.TYPE_CLASS_TEXT): EditText {
        val e=EditText(this); e.hint=hint; e.setHintTextColor(muted); e.setTextColor(white); e.inputType=type; return e
    }
    private fun saved(key:String, default:String="")=prefs.getString("$village:$key",default) ?: default
    private fun save(key:String,value:String){prefs.edit().putString("$village:$key",value).apply()}
    private fun records(key:String)=prefs.getString("$village:$key","") ?: ""
    private fun append(key:String,line:String){save(key,(records(key).takeIf{it.isNotBlank()}?.plus("\n") ?: "")+line)}
    private fun screen(title:String) {
        root=base()
        root.addView(text("⚔ COC VILLAGE MANAGER",20f,accent))
        root.addView(text("$village  •  $title",14f,muted))
        val nav=LinearLayout(this); nav.orientation=LinearLayout.HORIZONTAL
        nav.addView(button("Home"){showHome()},LinearLayout.LayoutParams(0,-2,1f))
        nav.addView(button("Switch"){switchVillage()},LinearLayout.LayoutParams(0,-2,1f))
        root.addView(nav)
        val sc=ScrollView(this); content=LinearLayout(this); content.orientation=LinearLayout.VERTICAL; content.setPadding(0,dp(8),0,dp(20)); sc.addView(content); root.addView(sc,LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
    }
    private fun switchVillage(){
        village=if(village=="Home Village") "Builder Base" else "Home Village"
        showHome()
    }
    private fun showHome(){
        screen("Dashboard")
        content.addView(text("Your village overview",22f))
        val stats=card("Resources")
        stats.addView(text("Gold: ${saved("gold","—")}   |   Elixir: ${saved("elixir","—")}"))
        stats.addView(text("Dark Elixir: ${saved("dark","—")}   |   Gems: ${saved("gems","—")}"))
        stats.addView(button("Update Resources"){resourceDialog()})
        content.addView(stats)
        val progress=card("Village Progress")
        progress.addView(text("Buildings tracked: ${records("buildings").lines().count{it.isNotBlank()}}"))
        progress.addView(text("Upgrade tasks: ${records("upgrades").lines().count{it.isNotBlank()}}"))
        progress.addView(text("Attack entries: ${records("attacks").lines().count{it.isNotBlank()}}"))
        content.addView(progress)
        listOf(
            "Buildings & Levels" to ::buildings,
            "Upgrade Planner" to ::planner,
            "Attack Log" to ::attacks,
            "Base Notes" to ::notes,
            "Screen Analyzer" to ::analyzer
        ).forEach{ (label,fn)-> content.addView(button(label){fn()}) }
    }
    private fun resourceDialog(){
        val fields=listOf("Gold","Elixir","Dark Elixir","Gems")
        val keys=listOf("gold","elixir","dark","gems")
        val box=LinearLayout(this); box.orientation=LinearLayout.VERTICAL; box.setPadding(dp(12),0,dp(12),0)
        val es=keys.mapIndexed{i,k->edit(fields[i],InputType.TYPE_CLASS_NUMBER).also{it.setText(saved(k));box.addView(it)}}
        AlertDialog.Builder(this).setTitle("Update resources").setView(box).setPositiveButton("Save"){_,_->keys.forEachIndexed{i,k->save(k,es[i].text.toString())};showHome()}.setNegativeButton("Cancel",null).show()
    }
    private fun buildings(){
        screen("Buildings")
        content.addView(text("Buildings and levels",22f))
        content.addView(button("Add building"){entryDialog("Building name","Level / details","buildings")})
        records("buildings").lines().filter{it.isNotBlank()}.forEach{content.addView(text("• $it"))}
        content.addView(button("Back"){showHome()})
    }
    private fun planner(){
        screen("Upgrade Planner")
        content.addView(text("Upgrade checklist",22f))
        content.addView(button("Add upgrade task"){entryDialog("Upgrade / target","Cost, duration, priority or notes","upgrades")})
        records("upgrades").lines().filter{it.isNotBlank()}.forEach{line->
            val row=LinearLayout(this);row.orientation=LinearLayout.HORIZONTAL
            row.addView(text(line,15f),LinearLayout.LayoutParams(0,-2,1f))
            row.addView(button("Done"){save("upgrades",records("upgrades").lines().filter{it!=line}.joinToString("\n"));planner()})
            content.addView(row)
        }
        content.addView(button("Back"){showHome()})
    }
    private fun attacks(){
        screen("Attack Log")
        content.addView(text("Record attack results",22f))
        content.addView(button("Add attack"){entryDialog("Result (win/loss)","Stars, loot, notes","attacks")})
        records("attacks").lines().filter{it.isNotBlank()}.forEach{content.addView(text("• $it"))}
        content.addView(button("Back"){showHome()})
    }
    private fun notes(){
        screen("Base Notes")
        content.addView(text("Saved notes",22f))
        val e=edit("Write base design notes…");e.minLines=5;e.setText(saved("basenotes"))
        content.addView(e);content.addView(button("Save notes"){save("basenotes",e.text.toString());Toast.makeText(this,"Saved",Toast.LENGTH_SHORT).show()})
        content.addView(button("Back"){showHome()})
    }
    private fun analyzer(){
        screen("Screen Analyzer")
        content.addView(text("Manual analysis workspace",22f))
        content.addView(text("Add observations from a screenshot or village inspection. This tool does not read or control the game automatically.",14f,muted))
        content.addView(button("Add observation"){entryDialog("Observation","Building, layout, weakness, suggestion","analysis")})
        records("analysis").lines().filter{it.isNotBlank()}.forEach{content.addView(text("• $it"))}
        content.addView(button("Back"){showHome()})
    }
    private fun entryDialog(title:String,hint:String,key:String){
        val box=LinearLayout(this);box.orientation=LinearLayout.VERTICAL;box.setPadding(dp(12),0,dp(12),0)
        val a=edit(title);val b=edit(hint);box.addView(a);box.addView(b)
        AlertDialog.Builder(this).setTitle(title).setView(box).setPositiveButton("Add"){_,_->if(a.text.isNotBlank()){append(key,a.text.toString()+" — "+b.text.toString());when(key){"buildings"->buildings();"upgrades"->planner();"attacks"->attacks();"analysis"->analyzer()}}}.setNegativeButton("Cancel",null).show()
    }
}
