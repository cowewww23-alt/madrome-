package com.my.browser

import android.content.SharedPreferences
import android.graphics.Color
import org.json.JSONArray

const val HOME = "https://home.local/"
const val DEF_PHRASES = "Привет!\nДобро пожаловать в мой браузер\nИщи что угодно"
const val DEF_LINKS = "Google|google.com\nYouTube|youtube.com\nGitHub|github.com\nWikipedia|wikipedia.org"
const val DEF_ACCENT = 0x8AB4F8
val FONT_FACES = arrayOf("sans-serif", "serif", "monospace", "casual", "sans-serif-condensed")
val FONT_CSS = arrayOf("system-ui,sans-serif", "Georgia,serif", "monospace", "cursive", "'Roboto Condensed',sans-serif")

private const val G_SVG = """<svg viewBox="0 0 48 48"><path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/><path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/><path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/><path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/></svg>"""
private const val S_SVG = """<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/></svg>"""
private const val AI_SVG = """<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><circle cx="10" cy="12" r="6"/><path d="M14.5 16.5l5 5"/><path d="M18 2.5c.4 2 1 2.6 3 3-2 .4-2.6 1-3 3-.4-2-1-2.6-3-3 2-.4 2.6-1 3-3z" fill="currentColor" stroke="none"/></svg>"""
private const val INC_SVG = """<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3.5 10h17M6.5 10l1.6-5.5h7.8L17.5 10"/><circle cx="8" cy="16.5" r="2.8"/><circle cx="16" cy="16.5" r="2.8"/><path d="M10.8 16.2c.8-.5 1.6-.5 2.4 0"/></svg>"""

private const val HOME_HTML = """<!DOCTYPE html><html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,user-scalable=no">
<style>
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{margin:0;height:100%;background:transparent;color:%TC%;font-family:%FF%}
body{overflow-y:auto;overflow-x:hidden;padding:%TOPP%px 16px 48px}
.w{max-width:560px;margin:0 auto}
#clock{text-align:center;font-size:%CS%px;font-weight:200;line-height:1;margin-bottom:14px;display:%CD%}
#logo{text-align:center;font-size:%LS%px;font-weight:500;letter-spacing:-.03em;line-height:1.15;margin:6px 0 %LM%px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;display:%LD%}
#type{text-align:center;font-size:%TS%px;min-height:1.5em;margin:0 0 18px;display:%TD%}
#cur{display:inline-block;width:2px;height:1.05em;margin-left:3px;background:%AC%;vertical-align:-.15em;animation:bl 1s steps(1) infinite}
@keyframes bl{50%{opacity:0}}
#inc{display:none;text-align:center;font-size:13px;opacity:.7;margin:0 0 14px}
form{margin:0 0 12px;display:flex;align-items:center;gap:14px;height:%PILLH%px;border-radius:%PILLR%px;background:%PILLB%;padding:0 20px}
form svg{width:24px;height:24px;flex:none}
input{flex:1;min-width:0;height:100%;border:0;background:transparent;color:%TC%;font:inherit;font-size:17px;outline:none;padding:0}
input::placeholder{color:%TC%;opacity:.72}
form:focus-within{box-shadow:0 0 0 2px %AC%}
#row{display:%BD%;gap:12px;margin-bottom:16px}
#row button{flex:1;height:48px;border:0;border-radius:%PILLR2%px;background:%PILLB%;color:%TC%;font:inherit;font-size:16px;display:flex;align-items:center;justify-content:center;gap:10px;padding:0 8px;white-space:nowrap}
#row button.on{box-shadow:inset 0 0 0 2px %AC%}
#row svg{width:22px;height:22px;flex:none}
#row button:active{opacity:.8}
.card{display:%CDS%;background:%CARDB%;border-radius:%CR%px;padding:22px 6px 14px}
#grid{display:grid;grid-template-columns:repeat(%COLS%,1fr);gap:16px 2px}
a.t{display:flex;flex-direction:column;align-items:center;color:inherit;text-decoration:none;min-width:0;padding:0 2px;-webkit-user-select:none;user-select:none;-webkit-touch-callout:none}
a.t i{width:%TL%px;height:%TL%px;border-radius:50%;background:%TILEB%;display:flex;align-items:center;justify-content:center;font-style:normal;font-size:calc(%TL%px*.4);font-weight:500;margin-bottom:8px;overflow:hidden;transition:transform .15s}
a.t i img{width:50%;height:50%;border-radius:4px}
a.t span{font-size:13px;max-width:100%;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;opacity:.85}
a.t:active i{transform:scale(.9)}
</style></head><body><div class="w">
<div id="clock"></div>
<div id="logo">%LOGO%</div>
<div id="type"><span id="t"></span><span id="cur"></span></div>
<div id="inc">Режим инкогнито: cookie и кэш удалятся при выходе</div>
<form id="f">%ICON%<input id="q" type="text" placeholder="%PLACE%" autocomplete="off" autocapitalize="off" enterkeyhint="search"></form>
<div id="row"><button id="ai">%AISVG%<span>Режим ИИ</span></button><button id="in">%INCSVG%<span id="inl">Инкогнито</span></button></div>
<div class="card" id="card"><div id="grid"></div></div>
</div>
<script>
var P=%PHR%,L=%LK%,SP=%SP%,CU=%CU%,INC=%INC%,PLUS=%PLUS%,TYPE=%TY%;
var Q=document.getElementById('q');
if(!CU)document.getElementById('cur').style.display='none';
var el=document.getElementById('t'),pi=0,pj=0,del=false;
function tick(){
 if(!TYPE||!P.length)return;
 var s=P[pi%P.length];
 if(!del){pj++;el.textContent=s.slice(0,pj);
  if(pj>=s.length){del=true;return setTimeout(tick,1500);}
  return setTimeout(tick,SP*(0.6+Math.random()*0.8));}
 pj--;el.textContent=s.slice(0,pj);
 if(pj<=0){del=false;pi++;}
 setTimeout(tick,SP/2);
}
tick();
function clk(){var d=new Date();document.getElementById('clock').textContent=('0'+d.getHours()).slice(-2)+':'+('0'+d.getMinutes()).slice(-2);}
clk();setInterval(clk,10000);
if(INC){document.getElementById('inc').style.display='block';document.getElementById('in').className='on';document.getElementById('inl').textContent='Выйти';}
var g=document.getElementById('grid');
L.forEach(function(l,n){
 var u=l[1];if(!/^[a-z]+:\/\//i.test(u))u='https://'+u;
 var host=u.replace(/^[a-z]+:\/\//i,'').split('/')[0];
 var a=document.createElement('a');a.className='t';a.href=u;
 var ic=document.createElement('i');ic.textContent=l[0].charAt(0).toUpperCase();
 var im=new Image();
 im.onload=function(){if(im.naturalWidth>16){ic.textContent='';ic.appendChild(im);}};
 im.src='https://www.google.com/s2/favicons?sz=64&domain='+encodeURIComponent(host);
 var sp=document.createElement('span');sp.textContent=l[0];
 a.appendChild(ic);a.appendChild(sp);
 var tm=null,lg=false;
 a.addEventListener('touchstart',function(){lg=false;tm=setTimeout(function(){lg=true;location.href='mybrowser://del?i='+n;},550);},{passive:true});
 var cl=function(){clearTimeout(tm);};
 a.addEventListener('touchend',cl);a.addEventListener('touchmove',cl);a.addEventListener('touchcancel',cl);
 a.addEventListener('click',function(e){if(lg){e.preventDefault();}});
 a.addEventListener('contextmenu',function(e){e.preventDefault();});
 g.appendChild(a);
});
if(PLUS){
 var a=document.createElement('a');a.className='t';a.href='mybrowser://add';
 var ic=document.createElement('i');ic.textContent='+';ic.style.fontSize='28px';ic.style.fontWeight='300';
 var sp=document.createElement('span');sp.textContent='Добавить';
 a.appendChild(ic);a.appendChild(sp);g.appendChild(a);
}
if(!g.children.length)document.getElementById('card').style.display='none';
document.getElementById('f').onsubmit=function(e){e.preventDefault();var q=Q.value.trim();if(q){Q.blur();location.href='mybrowser://search?q='+encodeURIComponent(q);}};
document.getElementById('ai').onclick=function(){location.href='mybrowser://ai?q='+encodeURIComponent(Q.value.trim());};
document.getElementById('in').onclick=function(){location.href='mybrowser://incognito';};
</script></body></html>"""

private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

/** Собирает стартовую страницу по настройкам. links — строки «Название|адрес». */
fun buildHome(sp: SharedPreferences, inc: Boolean, place: String, google: Boolean, links: List<String>): String {
    fun i(k: String, d: Int) = sp.getInt(k, d)
    fun b(k: String, d: Boolean) = sp.getBoolean(k, d)
    fun css(c: Int) = String.format("#%06X", c and 0xFFFFFF)
    fun rgba(c: Int, a: Int) = "rgba(${Color.red(c)},${Color.green(c)},${Color.blue(c)},${a / 100.0})"

    val tc = i("tc", 0xFFFFFF)
    val phr = JSONArray(sp.getString("h_phr", DEF_PHRASES)!!.split("\n").map { it.trim() }.filter { it.isNotEmpty() })
    val lk = JSONArray()
    for (ln in links) {
        val p = ln.split("|")
        lk.put(JSONArray(listOf(p[0].trim(), p[1].trim())))
    }
    val mode = i("h_logo", 0)
    val colored = listOf("G" to "#4285F4", "o" to "#EA4335", "o" to "#FBBC05", "g" to "#4285F4", "l" to "#34A853", "e" to "#EA4335")
        .joinToString("") { "<span style=\"color:${it.second}\">${it.first}</span>" }
    val logo = when (mode) {
        0 -> if (b("h_lcol", false)) colored else "Google"
        1 -> esc(sp.getString("h_logotext", "Мой браузер") ?: "")
        else -> ""
    }
    val pill = rgba(i("h_pill", 0x2E3447), i("h_pill_a", 100))
    val pr = i("h_pr", 28)

    return HOME_HTML
        .replace("%TC%", css(tc))
        .replace("%AC%", css(i("accent", DEF_ACCENT)))
        .replace("%FF%", FONT_CSS[i("font", 0).coerceIn(0, 4)])
        .replace("%TOPP%", i("h_top", 36).toString())
        .replace("%CS%", i("h_clocksize", 64).toString())
        .replace("%CD%", if (b("h_clock", false)) "block" else "none")
        .replace("%LS%", i("h_ls", 64).toString())
        .replace("%LM%", (i("h_ls", 64) / 3).toString())
        .replace("%LD%", if (mode == 2) "none" else "block")
        .replace("%LOGO%", logo)
        .replace("%TS%", i("h_size", 22).toString())
        .replace("%TD%", if (b("h_type", false)) "block" else "none")
        .replace("%TY%", b("h_type", false).toString())
        .replace("%PILLH%", i("h_ph", 56).toString())
        .replace("%PILLR2%", minOf(pr, 24).toString())
        .replace("%PILLR%", pr.toString())
        .replace("%PILLB%", pill)
        .replace("%ICON%", if (google) G_SVG else S_SVG)
        .replace("%PLACE%", esc(place))
        .replace("%BD%", if (b("h_btns", true)) "flex" else "none")
        .replace("%AISVG%", AI_SVG)
        .replace("%INCSVG%", INC_SVG)
        .replace("%CDS%", if (b("h_card", true)) "block" else "none")
        .replace("%CARDB%", rgba(i("h_cardc", 0x1E2029), i("h_card_a", 100)))
        .replace("%CR%", i("h_cr", 28).toString())
        .replace("%COLS%", i("h_cols", 4).toString())
        .replace("%TL%", i("h_tile", 56).toString())
        .replace("%TILEB%", rgba(tc, 10))
        .replace("%CU%", b("h_cursor", true).toString())
        .replace("%SP%", i("h_speed", 70).toString())
        .replace("%PLUS%", b("h_plus", true).toString())
        .replace("%INC%", inc.toString())
        .replace("%PHR%", phr.toString())
        .replace("%LK%", lk.toString())
}
