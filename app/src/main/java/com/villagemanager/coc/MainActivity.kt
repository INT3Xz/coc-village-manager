package com.villagemanager.coc

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("coc_manager", MODE_PRIVATE) }
    private var village = "Home Village"
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private val bg = Color.rgb(15,19,26)
    private val panel = Color.rgb(29,36,46)
    private val accent = Color.rgb(91,191,255)
    private val white = Color.WHITE
    private val muted = Color.rgb(180,190,205)

    private fun dp(n:Int) = (n * resources.displayMetrics.density).toInt()

    private fun txt(s:String,size:Float=15f,c:Int=white) =
        TextView(this).apply {
            text=s
            textSize=size
            setTextColor(c)
            setPadding(0,dp(5),0,dp(5))
        }

    private fun btn(s:String,f:()->Unit) =
        Button(this).apply {
            text=s
            setTextColor(white)
            backgroundTintList=android.content.res.ColorStateList.valueOf(panel)
            setOnClickListener { f() }
        }

    private fun card(s:String) =
        LinearLayout(this).apply {
            orientation=1
            setPadding(dp(12),dp(12),dp(12),dp(12))
            setBackgroundColor(panel)
            addView(txt(s,18f,accent))
        }

    private fun field(h:String,number:Boolean=false) =
        EditText(this).apply {
            hint=h
            setHintTextColor(muted)
            setTextColor(white)
            if(number) inputType=InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

    private fun key(k:String) = "$village:$k"
    private fun get(k:String) = prefs.getString(key(k),"") ?: ""
    private fun put(k:String,v:String) = prefs.edit().putString(key(k),v).apply()
    private fun lines(k:String) = get(k).split("\n").filter { it.isNotBlank() }

    private fun add(k:String,s:String) {
        put(k,(get(k).takeIf { it.isNotBlank() }?.plus("\n") ?: "")+s)
    }

    private fun shell(title:String) {
        root=LinearLayout(this).apply {
            orientation=1
            setPadding(dp(16),dp(12),dp(16),dp(12))
            setBackgroundColor(bg)
        }

        root.addView(txt("⚔ COC VILLAGE MANAGER",21f,accent))
        root.addView(txt("$village • $title",13f,muted))

        val bar=LinearLayout(this).apply { orientation=0 }

        bar.addView(btn("Dashboard"){dashboard()},
            LinearLayout.LayoutParams(0,-2,1f))

        bar.addView(btn("Switch Village"){
            village=if(village=="Home Village") "Builder Base" else "Home Village"
            dashboard()
        },LinearLayout.LayoutParams(0,-2,1f))

        root.addView(bar)

        val sc=ScrollView(this)
        content=LinearLayout(this).apply {
            orientation=1
            setPadding(0,dp(8),0,dp(30))
        }

        sc.addView(content)
        root.addView(sc,LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
    }

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        dashboard()
    }

    private fun dashboard() {
        shell("Dashboard")
        content.addView(txt("Village dashboard",24f))

        val res=card("Resources")
        listOf("Gold","Elixir","Dark Elixir","Gems").forEach {
            res.addView(txt("$it: ${get(it)}"))
        }
        res.addView(btn("Edit resources"){resourceForm()})
        content.addView(res)

        val summary=card("Overview")
        summary.addView(txt("Buildings: ${lines("buildings").size}"))
        summary.addView(txt("Planned upgrades: ${lines("upgrades").size}"))
        summary.addView(txt("Attack logs: ${lines("attacks").size}"))
        summary.addView(txt("Notes: ${lines("notes").size}"))
        content.addView(summary)

        val modules=listOf(
            "Buildings & Levels" to ::buildingScreen,
            "Upgrade Planner" to ::upgradeScreen,
            "Resource History" to ::resourceHistory,
            "Attack Log" to ::attackScreen,
            "Base Notes" to ::notesScreen,
            "Analyzer Notes" to ::analyzerScreen,
            "Settings / Export" to ::settingsScreen
        )

        modules.forEach {
            content.addView(btn(it.first){it.second()})
        }
    }

    private fun resourceForm() {
        val names=listOf("Gold","Elixir","Dark Elixir","Gems")
        val box=LinearLayout(this).apply { orientation=1 }
        val inputs=names.map {
            field(it,true).also { e -> box.addView(e) }
        }

        inputs.forEachIndexed { i,e -> e.setText(get(names[i])) }

        AlertDialog.Builder(this)
            .setTitle("Resources")
            .setView(box)
            .setPositiveButton("Save") { _,_ ->
                names.forEachIndexed { i,n -> put(n,inputs[i].text.toString()) }
                add("resourceHistory",
                    names.mapIndexed { i,n -> "$n ${inputs[i].text}" }.joinToString(" • "))
                dashboard()
            }
            .setNegativeButton("Cancel",null)
            .show()
    }

    private fun resourceHistory() {
        shell("Resource History")
        content.addView(txt("Resource snapshots",22f))
        lines("resourceHistory").reversed().forEach {
            content.addView(txt("• $it"))
        }
        content.addView(btn("Back"){dashboard()})
    }

    private fun buildingScreen() {
        shell("Buildings")
        content.addView(txt("Building registry",22f))
        content.addView(txt("Track level, target level, upgrade state and notes.",14f,muted))
        content.addView(btn("Add building"){
            dialogEntry("Building name","Current level","Target level / notes","buildings")
        })
        lines("buildings").forEach {
            entryRow(it,"buildings",::buildingScreen)
        }
    }

    private fun upgradeScreen() {
        shell("Planner")
        content.addView(txt("Upgrade queue",22f))
        content.addView(txt("Keep priorities and estimated costs/duration together.",14f,muted))
        content.addView(btn("Add upgrade"){
            dialogEntry("Upgrade / building","Priority","Cost • duration • notes","upgrades")
        })
        lines("upgrades").forEach {
            entryRow(it,"upgrades",::upgradeScreen)
        }
    }

    private fun attackScreen() {
        shell("Attack log")
        content.addView(txt("Attack records",22f))
        content.addView(btn("Log attack"){
            dialogEntry("Opponent / mode","Stars or result","Loot • trophies • notes","attacks")
        })
        lines("attacks").forEach {
            entryRow(it,"attacks",::attackScreen)
        }
    }

    private fun notesScreen() {
        shell("Notes")
        content.addView(txt("Village notes",22f))
        content.addView(btn("Add note"){
            dialogEntry("Note title","Note text","Extra detail","notes")
        })
        lines("notes").forEach {
            entryRow(it,"notes",::notesScreen)
        }
    }

    private fun analyzerScreen() {
        shell("Analyzer")
        content.addView(txt("Screenshot inspection notes",22f))
        content.addView(txt(
            "Use this workspace to record observations from screenshots manually. It does not connect to or control the game.",
            14f,muted
        ))
        content.addView(btn("Add observation"){
            dialogEntry("Observation","What you noticed","Suggested improvement","analysis")
        })
        lines("analysis").forEach {
            entryRow(it,"analysis",::analyzerScreen)
        }
    }

    private fun entryRow(s:String,k:String,refresh:()->Unit) {
        val r=LinearLayout(this).apply {
            orientation=0
            setPadding(dp(8),dp(5),dp(8),dp(5))
        }

        r.addView(txt("• $s",14f),LinearLayout.LayoutParams(0,-2,1f))

        r.addView(btn("Delete"){
            AlertDialog.Builder(this@MainActivity)
                .setMessage("Delete this entry?")
                .setPositiveButton("Delete") { _,_ ->
                    put(k,lines(k).filter { it!=s }.joinToString("\n"))
                    refresh()
                }
                .setNegativeButton("Cancel",null)
                .show()
        })

        content.addView(r)
    }

    private fun dialogEntry(title:String,h1:String,h2:String,k:String) {
        val box=LinearLayout(this).apply {
            orientation=1
            setPadding(dp(12),0,dp(12),0)
        }

        val a=field(title)
        val b=field(h1)
        val c=field(h2)

        box.addView(a)
        box.addView(b)
        box.addView(c)

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(box)
            .setPositiveButton("Save") { _,_ ->
                if(a.text.isNotBlank()) {
                    add(k,"${a.text} • ${b.text} • ${c.text}")
                    when(k) {
                        "buildings" -> buildingScreen()
                        "upgrades" -> upgradeScreen()
                        "attacks" -> attackScreen()
                        "notes" -> notesScreen()
                        "analysis" -> analyzerScreen()
                    }
                }
            }
            .setNegativeButton("Cancel",null)
            .show()
    }

    private fun settingsScreen() {
        shell("Settings")
        content.addView(txt("Backup / Export",22f))
        content.addView(txt("Copy the data summary below to keep a manual backup.",14f,muted))

        val all=listOf(
            "Resources" to listOf("Gold","Elixir","Dark Elixir","Gems").joinToString { "$it=${get(it)}" },
            "Buildings" to get("buildings"),
            "Upgrades" to get("upgrades"),
            "Attacks" to get("attacks"),
            "Notes" to get("notes"),
            "Analyzer" to get("analysis"),
            "Resource history" to get("resourceHistory")
        )

        val export=all.joinToString("\n\n") { it.first+"\n"+it.second }

        val tv=TextView(this).apply {
            text=export
            textSize=12f
            setTextColor(white)
            setPadding(dp(8),dp(8),dp(8),dp(8))
        }

        content.addView(tv)

        content.addView(btn("Enable text selection"){
            tv.setTextIsSelectable(true)
            Toast.makeText(
                this@MainActivity,
                "Long press text to select and copy",
                Toast.LENGTH_LONG
            ).show()
        })

        content.addView(btn("Back"){dashboard()})
    }
}
