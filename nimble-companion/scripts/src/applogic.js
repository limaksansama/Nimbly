/* =====================================================================
   NIMBLE COMPANION v2 — App Logic
   Part 1: core, state, derive engine, dice engine, router, sheet view
   ===================================================================== */
(function(){
"use strict";
const $=(s,el=document)=>el.querySelector(s);
const $$=(s,el=document)=>Array.from(el.querySelectorAll(s));
const N=window.NIMBLE, CL=window.NIMBLE_CLASSES;
const STORE="nimble.chars.v2", DRAFT="nimble.draft.v2";

/* ---------- icons ---------- */
const ICONS={
crest:`<svg viewBox="0 0 48 48" width="100%" height="100%"><defs><linearGradient id="cg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#e6c377"/><stop offset="1" stop-color="#c8452e"/></linearGradient></defs><path d="M24 3 41 12v15c0 9-7 15-17 18C14 42 7 36 7 27V12Z" fill="url(#cg)" stroke="#0c0a08" stroke-width="1.5"/><path d="M24 12 31 16v8c0 4-3 7-7 8-4-1-7-4-7-8v-8Z" fill="#0c0a08" opacity=".45"/><path d="m24 14 4 7 8 1-6 5 2 8-8-4-8 4 2-8-6-5 8-1Z" fill="url(#cg)"/></svg>`,
axe:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 4c3 0 6 1 6 4-2 0-4 1-5 2L9 6c1-1 3-2 5-2Z"/><path d="M9 6 4 11l9 9 3-3-6-8"/></svg>`,
dagger:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2v13M8 15h8M12 15v7M10 19l2 3 2-3"/></svg>`,
shield:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 3 5 6v6c0 4 3 7 7 9 4-2 7-5 7-9V6Z"/></svg>`,
bow:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M5 3c6 2 6 16 0 18M5 3l14 9-14 9"/></svg>`,
flame:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2c1 4-3 5-3 9a3 3 0 0 0 6 0c0-2-1-3-1-3 3 1 5 3 5 6a7 7 0 0 1-14 0c0-5 5-7 7-12Z"/></svg>`,
sword:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m14.5 5.5 4 4M5 21l1-4L16 7l1 1L7 20Z"/></svg>`,
eye:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/></svg>`,
sun:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="4"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M4.5 4.5l2 2M17.5 17.5l2 2M19.5 4.5l-2 2M6.5 17.5l-2 2"/></svg>`,
harp:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M6 3v15a3 3 0 0 0 3 3M6 3h3M18 3v15a3 3 0 0 1-3 3M18 3h-3M9 3v18M15 3v18M9 8h9M9 13h9M9 18h9"/></svg>`,
storm:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M6 4a5 5 0 0 1 9.6-1.5A4 4 0 0 1 18 10H7a3.5 3.5 0 0 1-1-6.9Z"/><path d="m13 12-3 5h4l-3 5"/></svg>`,
fist:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M7 11V7a2 2 0 0 1 4 0v4m0-3a2 2 0 0 1 4 0v3m0-2a2 2 0 0 1 4 0v6a6 6 0 0 1-6 6h-2a5 5 0 0 1-5-5v-4a2 2 0 0 1 1-1.7"/></svg>`,
dice:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="3"/><circle cx="8.5" cy="8.5" r="1.3" fill="currentColor"/><circle cx="15.5" cy="15.5" r="1.3" fill="currentColor"/><circle cx="12" cy="12" r="1.3" fill="currentColor"/></svg>`,
plus:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 5v14M5 12h14"/></svg>`,
search:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>`,
trash:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 7h16M9 7V5h6v2M6 7l1 13h10l1-13"/></svg>`,
rest:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 3a9 9 0 1 1-10 14 7 7 0 0 1 10-14Z"/><path d="M15 5a6.5 6.5 0 1 1-8 9 5 5 0 0 1 8-9Z"/></svg>`,
up:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 19V5M5 12l7-7 7 7"/></svg>`,
x:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M6 6l12 12M18 6 6 18"/></svg>`,
empty:`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="M12 3 4 7v6c0 4 3 7 8 8 5-1 8-4 8-8V7Z"/></svg>`
};
function el(t,c,h){const e=document.createElement(t);if(c)e.className=c;if(h!=null)e.innerHTML=h;return e}
function esc(s){return String(s==null?"":s).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]))}
function fmt(v){v=v||0;return v>=0?"+"+v:""+v}
function gp(v){return (v||0).toLocaleString()+" gp"}

/* ---------- class helpers ---------- */
function cobj(key){return CL[key]}
function allClasses(){return Object.entries(CL).filter(([k,c])=>c&&typeof c==="object"&&c.name&&!c.hidden).map(([k,c])=>({key:k,...c}))}
function aobj(key){return N.ANCESTRIES.find(a=>a.key===key)}
function bobj(key){return N.BACKGROUNDS.find(b=>b.key===key)}
function schoolColor(s){const sc=N.SCHOOLS.find(x=>x.key===s);return sc?sc.color:"#bdae72"}
function tierLabel(t){return t==="C"||t==="Cantrip"?"Cantrip":"Tier "+t}
function tierSort(t){return t==="C"?0:+t}

/* ---------- STATE ---------- */
let S={
  chars:[],route:"dashboard",tab:null,id:null,
  builder:null,comp:{q:"",cat:"classes",school:null,rarity:null,type:null},
  dice:{adv:0,dis:0,vicious:false,hist:[]},
  ui:{sheetTab:"actions",invQ:"",featFrom:1}
};
function load(){try{S.chars=JSON.parse(localStorage.getItem(STORE))||[]}catch(e){S.chars=[]}
  try{S.builder=JSON.parse(localStorage.getItem(DRAFT))||null}catch(e){S.builder=null}}
function save(){localStorage.setItem(STORE,JSON.stringify(S.chars))}
function saveDraft(){if(S.builder)localStorage.setItem(DRAFT,JSON.stringify(S.builder));else localStorage.removeItem(DRAFT)}
function uid(){return "c"+Date.now().toString(36)+Math.random().toString(36).slice(2,7)}
function getChar(id){return S.chars.find(c=>c.id===id)}
function cur(){return getChar(S.id)}

/* ---------- DERIVED ENGINE ---------- */
function stat(c,k){return c.stats[k]||0}
function keyVal(c){const cl=cobj(c.class);return cl?Math.max(...cl.keyStats.map(s=>stat(c,s))):0}
function keyStatKeys(c){const cl=cobj(c.class);return cl?cl.keyStats:[]}
function secStatKeys(c){return ["STR","DEX","INT","WIL"].filter(s=>!keyStatKeys(c).includes(s))}

function skillBonus(c,k){
  const sk=N.SKILLS.find(s=>s.key===k);if(!sk)return 0;
  let v=stat(c,sk.stat)+(c.skills?.[k]||0);
  const a=aobj(c.ancestry);
  if(a&&a.key==="human")v+=1;
  const b=bobj(c.background);
  if(b&&b.key==="wildone"&&k==="naturecraft")v+=1;
  if(b&&b.key==="historybuff"&&k==="lore"){} // situational
  return Math.min(12,v);
}
function skillAllocated(c,k){return c.skills?.[k]||0}
function skillPointsTotal(c){return 4+Math.max(0,(c.level||1)-1)}
function skillPointsSpent(c){return Object.values(c.skills||{}).reduce((a,b)=>a+(b||0),0)}

function hdSize(c){const cl=cobj(c.class);let d=cl?cl.hitDie:6;const a=aobj(c.ancestry);
  if(a&&a.key==="oozeling"){const st={4:6,6:8,8:10,10:12,12:20,20:20};d=st[d]||d}return d}
function hdMax(c){const a=aobj(c.ancestry);let m=c.level||1;if(a&&a.key==="dwarf")m+=2;return m}

function hpMaxCalc(c){
  // startHP + per-level: roll HD with advantage ≈ max(d)+avg(2nd)/2 → use ceil((d+1+d)/2) ≈ avg of (max,avg) — we track actual hpMax on level up; for level-set chars compute conservative: startHP + (level-1)*(ceil((d+1)*0.75)+STR? no)
  const cl=cobj(c.class);if(!cl)return 10;
  const d=hdSize(c);
  const perLvl=Math.round((d+1)*0.75); // expected advantage roll
  return cl.startHP+(Math.max(0,(c.level||1)-1))*(c._hpPerLvl||perLvl);
}

function woundsMax(c){const a=aobj(c.ancestry);const b=bobj(c.background);let m=6;
  if(a&&a.key==="dwarf")m+=1;
  if(a&&a.key==="planarbeing")m-=2;
  if(a&&a.key==="halfgiant")m+=4; // Mighty Endurance approximation? No — that's a Savage Arsenal. Half-Giant trait is reroll; keep 6.
  m+=0;
  if(b&&b.key==="retired")m-=1;
  if(b&&b.key==="protector")m+=3;
  return Math.max(1,m)}
/* fix: half-giant shouldn't add wounds */
function woundsMaxFixed(c){const a=aobj(c.ancestry);const b=bobj(c.background);let m=6;
  if(a&&a.key==="dwarf")m+=1;
  if(a&&a.key==="planarbeing")m-=2;
  if(b&&b.key==="retired")m-=1;
  if(b&&b.key==="protector")m+=3;
  return Math.max(1,m)}

function manaMax(c){const cl=cobj(c.class);if(!cl||!cl.mana)return 0;const lvl=c.level||1;
  if(lvl<2)return 0;const f=cl.mana.formula;
  if(f.startsWith("(INT"))return stat(c,"INT")*3+lvl;
  if(f.startsWith("(WIL"))return stat(c,"WIL")*3+lvl;
  if(f.startsWith("WIL+LVL"))return stat(c,"WIL")+lvl;
  return 0}
function tierUnlocked(c){const cl=cobj(c.class);if(!cl||!cl.mana)return 0;
  const t=cl.mana.tiers||{};let max=0;for(const [lv,ti] of Object.entries(t)){if((c.level||1)>=+lv)max=Math.max(max,ti)}return max}

function parseArmor(str,dex){if(!str)return 0;str=String(str);let base=0,add=0;
  const m=str.match(/^(\+?\d+)/);if(m)base=Math.abs(+m[1]);
  if(/DEX/.test(str)){let d=dex;const cap=str.match(/max\s*(\d)/i);if(cap)d=Math.min(d,+cap[1]);add=d}
  return base+add}

function armorCalc(c){
  const a=aobj(c.ancestry);let dex=stat(c,"DEX");
  let body=null,shield=null;
  (c.inventory||[]).forEach(it=>{if(it.equipped){if(["Cloth","Leather","Mail","Plate"].includes(it.cat))body=it;else if(it.cat==="Shield")shield=it}});
  let val,src;
  if(!body){
    if(c.class==="zephyr"){val=dex+stat(c,"STR");src="Iron Defense (DEX+STR)";if((c.level||1)>=13)val*=2}
    else{val=dex;src="Unarmored (DEX)"}
  }else{val=parseArmor(body.armor,dex);src=body.name}
  if(shield)val+=parseArmor(shield.armor,0);
  if(a&&a.key==="dragonborn")val+=1;
  if(a&&a.key==="turtlefolk")val+=4;
  const b=bobj(c.background);if(b&&b.key==="fearless")val-=1;
  return{val:Math.max(0,val),src,body,shield}}

function initiative(c){const a=aobj(c.ancestry);const b=bobj(c.background);let v=stat(c,"DEX");
  if(a&&a.key==="human")v+=1;if(b&&b.key==="fearless")v+=1;
  if(c.class==="zephyr"&&(c.level||1)>=2)v+=(c.level||1);
  return v}
function speed(c){const a=aobj(c.ancestry);let v=6;
  if(a&&a.key==="dwarf")v-=1;if(a&&a.key==="gnome")v-=1;if(a&&a.key==="elf")v+=1;if(a&&a.key==="turtlefolk")v-=2;
  if(c.class==="hunter"&&(c.level||1)>=4)v+=2;
  if(c.class==="zephyr"&&(c.level||1)>=2)v+=2;if(c.class==="zephyr"&&(c.level||1)>=9)v+=2;
  return Math.max(1,v)}

function savesMap(c){
  const cl=cobj(c.class);const a=aobj(c.ancestry);const b=bobj(c.background);
  let adv=cl?cl.saves.adv:null,dis=cl?cl.saves.dis:null;
  if(b&&b.key==="fearless"&&dis==="WIL"){} // fearless is fear immunity, not save
  const map={};
  ["STR","DEX","INT","WIL"].forEach(s=>map[s]="neutral");
  if(adv)map[adv]="adv";
  if(dis&&map[dis]!=="adv")map[dis]="dis";
  if(a&&a.key==="celestial"&&map[dis]==="dis")map[dis]="neutral",dis=null;
  if(a&&a.key==="fiendkin"){const first=["STR","DEX","INT","WIL"].find(s=>map[s]==="neutral");if(first)map[first]="adv"}
  return map}

function langsKnown(c){
  const known=["Common"];const a=aobj(c.ancestry);
  const b=bobj(c.background);
  if(b&&b.key==="goblinraised")known.push("Goblin");
  if(c.class==="cheat"&&(c.level||1)>=3)known.push("Thieves' Cant");
  (c.languages||[]).forEach(l=>known.push(l));
  return Array.from(new Set(known))}
function langSlots(c){return Math.max(0,stat(c,"INT"))}

function slotsMax(c){return 10+stat(c,"STR")}
function slotsUsed(c){return (c.inventory||[]).reduce((a,it)=>a+(it.slots||1)*(it.qty||1),0)}

function derive(c){const cl=cobj(c.class);const a=aobj(c.ancestry);const b=bobj(c.background);
  return{
    hpMax:c.hpMax||hpMaxCalc(c),hdSize:hdSize(c),hdMax:hdMax(c),
    woundsMax:woundsMaxFixed(c),manaMax:manaMax(c),tier:tierUnlocked(c),
    armor:armorCalc(c),initiative:initiative(c),speed:speed(c),
    slotsMax:slotsMax(c),slotsUsed:slotsUsed(c),keyVal:keyVal(c),
    saves:savesMap(c),langs:langsKnown(c),langSlots:langSlots(c)
  }}

/* class feature getters for current level */
function featuresTo(c,lvl){const cl=cobj(c.class);if(!cl)return[];
  const out=[];for(let l=1;l<=lvl;l++){(cl.progression[l]||[]).forEach(f=>out.push({lvl:l,text:f}))}
  // subclass features
  if(c.subclass){const sub=cl.subclasses.find(s=>s.name===c.subclass);
    if(sub)for(const [l,arr] of Object.entries(sub.features)){if(+l<=lvl)arr.forEach(f=>out.push({lvl:+l,text:f,sub:true}))}}
  return out}

/* ---------- DICE ENGINE (Nimble rules) ---------- */
function rnd(n){return 1+Math.floor(Math.random()*n)}
function parseExpr(ex){
  ex=String(ex).trim();
  const m=ex.match(/^(\d*)d(\d+)(?:\s*([+-])\s*(\w+))?$/i);
  if(!m)return null;
  return{count:m[1]?+m[1]:1,sides:+m[2],modTok:m[4]?((m[3]==="-"?-1:1)*1)+"|"+m[4]:null,modRaw:m[4]||null,modSign:m[3]==="-"?-1:1};
}
function modVal(c,raw){
  if(!raw)return 0;
  const u=raw.toUpperCase();
  if(u==="KEY")return keyVal(c);
  if(["STR","DEX","INT","WIL"].includes(u))return stat(c,u);
  if(/^\d+$/.test(raw))return +raw;
  return 0;
}
/* roll damage/attack expr with Nimble primary-die + exploding crits.
   Async: when 3D dice are enabled, the base dice (primary pool + non-primary)
   are rolled by the @3d-dice/dice-box overlay and those exact values feed the
   result; exploding crits and vicious dice roll instantly with rnd(). If 3D is
   off or fails to return values, everything falls back to rnd(). */
async function rollExpr(ex,c,opts={}){
  const p=parseExpr(ex);if(!p)return null;
  const extra=(opts.adv?1:0)+(opts.dis?1:0);
  const baseCount=(1+extra)+(p.count-1);
  let _v=(window.Dice3D&&window.Dice3D.enabled)?await window.Dice3D.rollValues(`${baseCount}d${p.sides}`):null;
  const take=()=>(_v&&_v.length)?_v.shift():rnd(p.sides);
  const pool=[];for(let i=0;i<1+extra;i++)pool.push(take());
  const primary=opts.adv?Math.max(...pool):opts.dis?Math.min(...pool):pool[0];
  const dice=[{v:primary,primary:true}];
  let crit=false,exploded=0;
  if(primary===p.sides){crit=true;let r=primary;
    while(r===p.sides&&exploded<25){r=rnd(p.sides);dice.push({v:r,exploded:true});exploded++}}
  for(let i=1;i<p.count;i++)dice.push({v:take()});
  if(crit&&opts.vicious){dice.push({v:rnd(p.sides),vicious:true})}
  const miss=primary===1;
  const mod=modVal(c,p.modRaw)*(p.modSign||1);
  const total=dice.reduce((a,d)=>a+d.v,0)+mod+(opts.flat||0);
  return{expr:ex,dice,mod,total,crit,miss,sides:p.sides,primary};
}
async function rollD20(bonus,opts={}){
  const n=1+(opts.adv?1:0)+(opts.dis?1:0);
  let _v=(window.Dice3D&&window.Dice3D.enabled)?await window.Dice3D.rollValues(`${n}d20`):null;
  const pool=[];for(let i=0;i<n;i++)pool.push(_v&&_v.length?_v.shift():rnd(20));
  const nat=opts.adv?Math.max(...pool):opts.dis?Math.min(...pool):pool[0];
  return{pool,nat,total:nat+(bonus||0),fumble:nat===1,crit:nat===20};
}
/* Hit Die roll with advantage (roll 2, keep highest). Routed through 3D when on. */
async function rollHD(sides){
  if(!(window.Dice3D&&window.Dice3D.enabled))return Math.max(rnd(sides),rnd(sides));
  const v=await window.Dice3D.rollValues(`2d${sides}`);
  if(!v||v.length<2)return Math.max(rnd(sides),rnd(sides));
  return Math.max(v[0],v[1]);
}
/* KEY dice: stat before die => stat count of dice */
function rollKey(c,statKey,sides){const n=Math.max(1,stat(c,statKey));const d=[];let t=0;
  for(let i=0;i<n;i++){const v=rnd(sides);d.push(v);t+=v}
  return{stat:statKey,sides,n,dice:d,total:t}}

/* ---------- ROUTER ---------- */
function go(route,o={}){
  S.route=route;
  if(o.tab!==undefined)S.tab=o.tab;
  if(o.id)S.id=o.id;
  if(o.compCat!==undefined)S.comp.cat=o.compCat;
  if(o.q!==undefined)S.comp.q=o.q;
  if(o.sheetTab)S.ui.sheetTab=o.sheetTab;
  render();window.scrollTo(0,0);
}
function routeFrom(el_){
  const r=el_.dataset.route,t=el_.dataset.tab;
  if(r)go(r,{tab:t});
}

/* ---------- RENDER ---------- */
const TITLES={dashboard:"Dashboard",builder:"Character Builder",sheet:"Character Sheet",levelup:"Level Up",dice:"Dice Roller",compendium:"Compendium",about:"About & Data"};
function render(){
  $$(".nv").forEach(n=>n.classList.toggle("on",n.dataset.route===S.route&&(!n.dataset.tab||n.dataset.tab===S.tab)&&!(S.route==="compendium"&&!n.dataset.tab)));
  $$(".mnav").forEach(n=>n.classList.toggle("on",n.dataset.route===S.route&&(S.route!=="compendium"||!n.dataset.tab||n.dataset.tab===S.tab)));
  let cr=`<b>Nimble Companion</b> &middot; ${TITLES[S.route]||S.route}`;
  if(S.route==="compendium"&&S.tab)cr+=` &middot; ${S.tab}`;
  const c=cur();if(S.route==="sheet"&&c)cr=`<b>${esc(c.name)}</b> &middot; Level ${c.level} Sheet`;
  $("#crumbs").innerHTML=cr;
  const v=$("#view");v.innerHTML="";
  switch(S.route){
    case"dashboard":V.dashboard(v);break;
    case"builder":V.builder(v);break;
    case"sheet":V.sheet(v);break;
    case"levelup":V.levelup(v);break;
    case"dice":V.dice(v);break;
    case"compendium":V.compendium(v);break;
    case"about":V.about(v);break;
    default:V.dashboard(v);
  }
}

/* ---------- SHARED FRAGMENTS ---------- */
function schoolBadge(s){return `<span class="badge" style="color:${schoolColor(s)};border-color:${schoolColor(s)}55">${s}</span>`}
function rarityBadge(r){const key=(r||"").toLowerCase().replace(/[^a-z]/g,"");
  const colors={common:"var(--r-common)",uncommon:"var(--r-uncommon)",rare:"var(--r-rare)",veryrare:"var(--r-veryrare)",legendary:"var(--r-legendary)"};
  const col=colors[key]||"var(--r-common)";
  return `<span class="badge" style="color:${col};border-color:${col}66">${esc(r||"")}</span>`}

function modal(html){$("#modal").innerHTML=html;$("#modalBg").classList.add("on")}
function closeModal(){$("#modalBg").classList.remove("on")}
let toastT;
function toast(m){let t=$("#toast");if(!t){t=el("div","toast");t.id="toast";document.body.appendChild(t)}
  t.textContent=m;t.style.display="block";clearTimeout(toastT);toastT=setTimeout(()=>t.style.display="none",2200)}

/* =====================================================================
   SHEET VIEW (DDB-style 3-column)
   ===================================================================== */
const SHEET_TABS=[["actions","Actions"],["spells","Spells"],["inventory","Inventory"],["features","Features"],["background","Bio"],["notes","Notes"]];

function V(){}

/* ---------- sheet ---------- */
V.sheet=function(v){
  const c=cur();if(!c){v.innerHTML='<div class="panel empty">No hero selected. <span class="btn sm brass" onclick="location.hash=\'dashboard\'">Go to Dashboard</span></div>';return}
  if(window.Dice3D)window.Dice3D.prewarm();
  const d=derive(c);const cl=cobj(c.class);const a=aobj(c.ancestry);const b=bobj(c.background);

  /* header */
  const head=el("div","sheet-head");
  head.innerHTML=`
    <div class="portrait-lg">${esc((c.name||"?")[0].toUpperCase())}</div>
    <div class="sh-who">
      <h1>${esc(c.name)}</h1>
      <div class="sub">Level ${c.level} ${cl.name}${c.subclass?` &middot; ${esc(c.subclass)}`:""}</div>
      <div class="sub2">${a?a.name:""} &middot; ${b?esc(b.name):""} ${c.motivation?"&middot; "+esc(c.motivation):""}</div>
    </div>
    <div class="sh-actions">
      <button class="btn red" id="shRest">${ICONS.rest} Safe Rest</button>
      <button class="btn lvl" id="shLvl">${ICONS.up} Level Up</button>
      <button class="btn ghost" id="shDice">${ICONS.dice} Dice</button>
      <button class="btn ghost sm" id="shExp">Export</button>
      <button class="btn ghost sm" id="shDup">Duplicate</button>
      <button class="btn ghost sm del" id="shDel" title="Delete hero">${ICONS.trash}</button>
    </div>`;
  v.appendChild(head);
  head.querySelector("#shLvl").onclick=()=>go("levelup",{id:c.id});
  head.querySelector("#shRest").onclick=()=>{c.hpCur=d.hpMax;c.hdCur=d.hdMax;c.manaCur=d.manaMax;if(c.wounds>0)c.wounds--;c.conditions=[];save();toast("Safe Rest: HP, HD, mana restored; 1 Wound healed.");render()};
  head.querySelector("#shDice").onclick=()=>go("dice");
  head.querySelector("#shExp").onclick=()=>exportChar(c);
  head.querySelector("#shDup").onclick=()=>{const n=JSON.parse(JSON.stringify(c));n.id=uid();n.name=c.name+" II";S.chars.push(n);save();toast("Duplicated.");go("dashboard")};
  head.querySelector("#shDel").onclick=()=>{if(confirm(`Delete ${c.name}? This cannot be undone.`)){S.chars=S.chars.filter(x=>x.id!==c.id);save();toast("Hero deleted.");go("dashboard")}};

  /* stat medallions + HP */
  const strip=el("div","stat-strip");
  strip.innerHTML=N.STATS.map(s=>{
    const isKey=keyStatKeys(c).includes(s.key);
    return `<div class="medallion ${isKey?"key":""}" style="--sc:var(--${s.color})" title="${esc(s.name)}: ${esc(s.desc)}">
      <div class="m-name">${s.key}</div>
      <div class="m-ring"><b>${fmt(stat(c,s.key))}</b></div>
      <div class="m-name" style="color:var(--${s.color});letter-spacing:.06em;text-transform:none">${s.name}</div>
    </div>`}).join("")+`
    <div class="hp-panel ${(pct2=>pct2<=25?"low":pct2<=55?"warn":"")(Math.max(0,Math.round(c.hpCur/d.hpMax*100)))}">
      <div>
        <div class="panel-title" style="border:0;margin:0;padding:0 0 6px">Hit Points <span class="ph-r">dying at 0 &middot; 6 Wounds = death</span></div>
        <div class="hp-big"><span class="hp-val">${c.hpCur}</span><span class="hp-max">/ ${d.hpMax} max</span>${c.hpCur===0?'<span class="badge red" style="margin-left:8px">DYING</span>':c.hpCur<=d.hpMax/2?'<span class="badge" style="margin-left:8px;border-color:var(--brass-dk);color:var(--brass2)">BLOODIED</span>':""}</div>
        <div class="hp-bar ${(pct=>pct<=25?"low":pct<=55?"warn":"")(Math.max(0,Math.round(c.hpCur/d.hpMax*100)))}"><i style="width:${Math.max(0,Math.round(c.hpCur/d.hpMax*100))}%"></i></div>
        <div class="hp-row">
          <div class="flex gap" style="align-items:center"><span class="muted small">HEAL/DAMAGE</span>
          <input class="input" id="hpAdj" type="number" value="5" style="width:64px;padding:5px 8px">
          <button class="btn sm red" id="hpDmg">Damage</button>
          <button class="btn sm ghost" id="hpHeal" style="border-color:var(--brass-dk);color:var(--brass2)">Heal</button></div>
        </div>
      </div>
      <div class="hp-side">
        <div class="hd-line"><span>Hit Dice &middot; d${d.hdSize}</span>
          <span class="mini-track"><button class="mt-btn" data-tr="hd" data-d="-1">&minus;</button><b>${c.hdCur}</b><span style="color:var(--tx4)">/${d.hdMax}</span><button class="mt-btn" data-tr="hd" data-d="1">+</button></span></div>
        ${d.manaMax?`<div class="hd-line"><span>Mana &middot; ${cl.mana.formula}</span>
          <span class="mini-track"><button class="mt-btn" data-tr="mana" data-d="-1">&minus;</button><b>${c.manaCur}</b><span style="color:var(--tx4)">/${d.manaMax}</span><button class="mt-btn" data-tr="mana" data-d="1">+</button></span></div>
          <div class="hd-line"><span>Tiers unlocked</span><span class="tier-pill">${d.tier?("Tier "+d.tier):"Cantrips"}</span></div>`:""}
        <div class="hd-line"><span>Wounds</span>
          <span class="mini-track"><button class="mt-btn" data-tr="wnd" data-d="-1">&minus;</button><b class="${c.wounds?"wounded":""}">${c.wounds}</b><span style="color:var(--tx4)">/${d.woundsMax}</span><button class="mt-btn" data-tr="wnd" data-d="1">+</button></span></div>
      </div>
    </div>`;
  v.appendChild(strip);
  /* KEY legend */
  const legend=el("div","small");
  legend.style.cssText="display:flex;gap:14px;flex-wrap:wrap;color:var(--tx3);margin:-6px 0 12px;padding:0 2px";
  legend.innerHTML=`<span><b style="color:var(--brass2)">KEY</b> = your class's primary stat (${keyStatKeys(c).join(" &amp; ")}) — used when an ability says KEY</span>
    <span>Save DC = 10 + KEY (${10+d.keyVal})</span>`;
  v.appendChild(legend);
  /* HP actions */
  const dmg=c2=>{const n=Math.max(1,parseInt($("#hpAdj").value)||5);c.hpCur=Math.max(0,c.hpCur-n);
    if(c.hpCur===0){if(!c.conditions.includes("Dying")){c.conditions.push("Dying");c.wounds=(c.wounds||0)+1;toast("0 HP — Dying! Wound gained.")}}
    save();render()};
  const heal=c2=>{const n=Math.max(1,parseInt($("#hpAdj").value)||5);c.hpCur=Math.min(d.hpMax,c.hpCur+n);
    if(c.hpCur>0)c.conditions=c.conditions.filter(x=>x!=="Dying");save();render()};
  strip.querySelector("#hpDmg").onclick=dmg;strip.querySelector("#hpHeal").onclick=heal;
  strip.querySelectorAll(".mt-btn").forEach(btn=>btn.onclick=()=>{
    const tr=btn.dataset.tr,dir=+btn.dataset.d;const c2=cur();const d2=derive(c2);
    if(tr==="hd")c2.hdCur=Math.max(0,Math.min(d2.hdMax,c2.hdCur+dir));
    if(tr==="mana")c2.manaCur=Math.max(0,Math.min(d2.manaMax,c2.manaCur+dir));
    if(tr==="wnd"){c2.wounds=Math.max(0,c2.wounds+dir)}
    save();render()});

  /* hex row: AC, initiative, speed, saveDC, senses */
  const hexrow=el("div","hexrow");
  hexrow.innerHTML=`
    <div class="hexcell"><div class="hex red"><b>${d.armor.val}</b></div><div class="hx-l">Armor</div><div class="hx-s">${esc(d.armor.src)}</div></div>
    <div class="hexcell"><div class="hex"><b>${fmt(d.initiative)}</b></div><div class="hx-l">Initiative</div><div class="hx-s">DEX${c.class==="zephyr"&&c.level>=2?" + LVL":""}${a&&a.key==="elf"?" (advantage)":""}</div></div>
    <div class="hexcell"><div class="hex"><b>${d.speed}</b></div><div class="hx-l">Speed</div><div class="hx-s">spaces</div></div>
    <div class="hexcell"><div class="hex"><b>${10+d.keyVal}</b></div><div class="hx-l">Save DC</div><div class="hx-s">10 + KEY</div></div>
    <div class="hexcell"><div class="hex"><b>${d.woundsMax}</b></div><div class="hx-l">Max Wounds</div><div class="hx-s">die at max</div></div>`;
  v.appendChild(hexrow);

  /* 3-column grid */
  const grid=el("div","sheet-grid");
  const colA=el("div");const colB=el("div","col-main");const colC=el("div");
  grid.append(colA,colB,colC);v.appendChild(grid);

  /* --- column A: saves, skills, proficiencies --- */
  colA.innerHTML=`
    <div class="panel mbs">
      <div class="panel-title">Saving Throws <span class="ph-r">d20 + stat</span></div>
      ${N.STATS.map(s=>{const m=d.saves[s.key];return `<div class="save-row ${m==="adv"?"adv":m==="dis"?"dis":""}">
        <span class="sv-mark">${m==="adv"?"+":m==="dis"?"&minus;":""}</span>
        <span class="sv-name t-${s.color.toLowerCase()}">${s.key} Save</span>
        <span class="sv-val">${fmt(stat(c,s.key))}</span></div>`}).join("")}
      <div class="small muted" style="padding:6px 8px">Nat 1 always fails &middot; nat 20 always saves. You may choose to fail any save instead of rolling.</div>
    </div>
    <div class="panel mbs">
      <div class="panel-title">Skills <span class="ph-r">${skillPointsSpent(c)}/${skillPointsTotal(c)} pts</span></div>
      <div class="skills-list">
      ${N.SKILLS.map(sk=>{const alloc=skillAllocated(c,sk.key);const tot=skillBonus(c,sk.key);
        return `<div class="skill-row ${alloc>0?"trained":""}" data-sk="${sk.key}" title="${esc(sk.desc)}">
          <span class="sk-dot"></span><span class="sk-name">${sk.name}</span>
          <span class="sk-stat t-${sk.stat.toLowerCase()}">${sk.stat}</span>
          <span class="sk-val">${fmt(tot)}</span></div>`}).join("")}
      </div>
    </div>
    <div class="panel mbs">
      <div class="panel-title">Proficiencies</div>
      <div class="kv"><span class="k">Armor</span><span class="v">${esc(cl.armor)}</span></div>
      <div class="kv"><span class="k">Weapons</span><span class="v">${esc(cl.weapons)}</span></div>
      <div class="kv"><span class="k">Languages</span><span class="v">${d.langs.join(", ")}</span></div>
      <div class="kv"><span class="k">Slots</span><span class="v">${d.slotsUsed} / ${d.slotsMax} (10+STR)</span></div>
      <div class="kv"><span class="k">Ancestry trait</span><span class="v small">${a?esc(a.trait.name):""}</span></div>
    </div>`;

  /* skill roll modal */
  colA.querySelectorAll(".skill-row").forEach(r=>r.onclick=async()=>{
    const sk=N.SKILLS.find(x=>x.key===r.dataset.sk);
    const res=await rollD20(skillBonus(c,sk.key),{});
    const skey=sk.stat.toLowerCase();
    modal(`<h3>${esc(sk.name)} Check</h3>
      <div class="dice-stage" style="margin-bottom:12px">
        <div class="d-total ${res.fumble?"miss":res.crit?"crit":""}">${res.total}</div>
        <div class="d-expr">${sk.stat} + points &middot; d20</div>
        <div class="d-dice"><span class="die primary">${res.nat}</span><span class="die">+${skillBonus(c,sk.key)}</span></div>
      </div>
      <div class="small muted">${res.fumble?"<b class='t-red'>Fumble — nat 1 always fails.</b>":res.crit?"<b class='t-gold'>Nat 20 always succeeds!</b>":"Compare to the DC (typically 8–20)."}</div>
      <div class="flex gap mt"><button class="btn ghost sm" onclick="document.getElementById('modalBg').classList.remove('on')">Close</button></div>`);
  });

  /* --- column B: conditions + class resource + actions reference --- */
  const cl2=cobj(c.class);
  let bHTML="";
  /* class resource (only for non-mana classes — mana already lives in the HP panel) */
  if(cl2.resource&&cl2.resource.name!=="Mana"){
    bHTML+=`<div class="panel accent mbs">
      <div class="panel-title">${esc(cl2.resource.name)} <span class="ph-r">${esc(cl.name)}</span></div>
      <div class="small" style="color:var(--tx2)">${esc(cl2.resource.desc)}</div>
    </div>`;
  }
  /* conditions */
  const active=(c.conditions||[]).filter(n=>N.CONDITIONS.some(x=>x.name===n));
  const inactive=N.CONDITIONS.filter(x=>!active.includes(x.name));
  bHTML+=`<div class="panel mbs">
    <div class="panel-title">Conditions <span class="ph-r">${active.length?active.length+" active":"none active"}</span></div>
    ${active.length?`<div class="flex gap wrap mbs">${active.map(n=>{
      const co=N.CONDITIONS.find(x=>x.name===n);
      return `<span class="badge red" data-cond="${esc(n)}" title="${esc(co?co.text:"")}" style="cursor:pointer">${esc(n)} &times;</span>`}).join("")}</div>
      <div class="small muted mbs">Tap a condition to clear it.</div>`:""}
    <div class="fchips" style="border:0;padding:4px 0 6px;margin-bottom:4px">
      ${inactive.map(co=>`<span class="chip" data-cond="${esc(co.name)}" title="${esc(co.text)}" style="opacity:.75">${esc(co.name)}</span>`).join("")}
    </div>
    <div class="small muted">Tap to apply a condition to your hero.</div>
  </div>`;
  /* heroic actions & reactions */
  bHTML+=`<div class="panel mbs">
    <div class="panel-title">Heroic Actions <span class="ph-r">3 / turn</span></div>
    ${N.HEROIC_ACTIONS.map(a=>`<div class="feat"><div class="f-name">${a.name}</div><div class="f-text">${a.text}</div></div>`).join("")}
    <div class="divider"></div>
    <div class="panel-title">Reactions <span class="ph-r">cost 1 action &middot; off-turn</span></div>
    ${N.REACTIONS.map(r=>`<div class="feat red"><div class="f-name">${r.name}</div><div class="f-text">${r.text}</div></div>`).join("")}
  </div>`;
  colB.innerHTML=bHTML;
  colB.querySelectorAll("[data-cond]").forEach(cd=>cd.onclick=()=>{
    const name=cd.dataset.cond;c.conditions=c.conditions||[];
    if(c.conditions.includes(name))c.conditions=c.conditions.filter(x=>x!==name);
    else{c.conditions.push(name);
      const co=N.CONDITIONS.find(x=>x.name===name);
      if(co)modal(`<h3>${esc(co.name)} applied</h3><p class="small">${esc(co.text)}</p><div class="flex gap"><button class="btn ghost sm" onclick="document.getElementById('modalBg').classList.remove('on')">Close</button></div>`)}
    save();render()});

  /* --- column C: tabbed panel --- */
  const tw=el("div","panel");tw.style.padding="8px 14px 14px";
  const tb=el("div","tabbar");
  SHEET_TABS.forEach(([k,l])=>{const t=el("div","tab"+(S.ui.sheetTab===k?" on":""));t.textContent=l;t.onclick=()=>{S.ui.sheetTab=k;render()};tb.appendChild(t)});
  const tp=el("div","tab-panel on");
  tw.append(tb,tp);colC.appendChild(tw);
  switch(S.ui.sheetTab){
    case"actions":sheetActions(tp,c,d);break;
    case"spells":sheetSpells(tp,c,d);break;
    case"inventory":sheetInventory(tp,c,d);break;
    case"features":sheetFeatures(tp,c,d);break;
    case"background":sheetBackground(tp,c,d);break;
    case"notes":sheetNotes(tp,c);break;
  }
};

/* ---- sheet: ACTIONS tab ---- */
function sheetActions(tp,c,d){
  const weapons=(c.inventory||[]).filter(it=>it.cat==="Weapon"||it.cat==="Melee"||it.cat==="Ranged");
  const unarmed={name:"Unarmed Strike",damage:"1d4+STR",type:"Bludgeoning",props:[]};
  const list=weapons.length?[...weapons]:[unarmed];
  let html=`<div class="fchips">
    <span class="chip on">All</span><span class="chip">Attack</span><span class="chip">Action</span><span class="chip">Reaction</span>
  </div>
  <div class="act-row hd"><span>Attack</span><span class="num hide-sm">To Hit</span><span class="hide-sm">Damage</span><span class="num">Crit</span><span></span></div>`;
  list.forEach((w,i)=>{
    const p=parseExpr(w.damage);
    const toHit=p?(p.modRaw?modVal(c,p.modRaw)*(p.modSign||1):0):0;
    const maxDmg=p?p.count*p.sides+Math.max(0,toHit):0;
    html+=`<div class="act-row">
      <span class="an">${esc(w.name)}${w.props&&w.props.length?`<small>${esc(w.props.join(" &middot; "))}</small>`:""}${w.type?`<small>${esc(w.type)}</small>`:""}</span>
      <span class="num hide-sm">${fmt(toHit)}</span>
      <span class="hide-sm" style="color:var(--tx2)">${esc(w.damage)}</span>
      <span class="num crit">${maxDmg?maxDmg:"&mdash;"}</span>
      <button class="btn xs red rollbtn" data-roll="${i}">${ICONS.dice}</button>
    </div>`;
  });
  tp.innerHTML=html;
  tp.querySelectorAll("[data-roll]").forEach(btn=>btn.onclick=async()=>{
    const w=list[+btn.dataset.roll];
    const res=await rollExpr(w.damage,c,{vicious:(w.props||[]).includes("Vicious")});
    showRollModal(w.name,w.damage,res);
  });
  /* class signature ability quick reference */
  const cl=cobj(c.class);
  const sig=document.createElement("div");
  sig.className="mt";
  sig.innerHTML=`<div class="feat red"><div class="f-name">${esc(cl.resource?cl.resource.name:"Signature")} <span class="lvl-t">${esc(cl.name)}</span></div>
    <div class="f-text">${cl.resource?esc(cl.resource.desc):""}</div></div>`;
  tp.appendChild(sig);
}

/* ---- sheet: SPELLS tab ---- */
function sheetSpells(tp,c,d){
  const cl=cobj(c.class);
  if(!cl.mana){
    tp.innerHTML=`<div class="empty" style="padding:26px 10px">${esc(cl.name)} casts no tiered spells.<br><span class="small">Anyone can cast from a scroll (no mana needed; DC 10 Arcana if you don't know the school) or a wand (DC 10+tier Arcana if not proficient).</span></div>`;
    return;
  }
  const schools=cl.mana.schools.filter(s=>N.SCHOOLS.some(x=>x.key===s));
  const tier=tierUnlocked(c);
  let html=`<div class="fchips">
    <span class="chip on">All Schools</span>
    ${schools.map(s=>`<span class="chip" style="color:${schoolColor(s)}">${s}</span>`).join("")}
    <span class="chip">Cantrips</span><span class="chip">Tier ${tier||1}+</span>
  </div>
  <div class="kv"><span class="k">Mana pool</span><span class="v">${c.manaCur}/${d.manaMax} &middot; ${esc(cl.mana.formula)}</span></div>
  <div class="kv"><span class="k">Recharge</span><span class="v">${esc(cl.mana.recharge)}</span></div>
  <div class="kv"><span class="k">Tiers unlocked</span><span class="v">${tier?"Up to Tier "+tier:"Cantrips only (tier 1 at level 2)"}</span></div>
  <div class="kv"><span class="k">Cantrips</span><span class="v">free (no mana)</span></div>
  <div class="small muted mts">Mana cost = tier &middot; upcast to your unlocked tier &middot; AoE/multi-target spells never miss or crit (one roll applies to all) &middot; your save DC = ${10+d.keyVal}.</div>`;
  tp.innerHTML=html;
  schools.forEach(sch=>{
    const spells=N.SPELLS.filter(s=>s.school===sch&&s.tier!=="C").sort((a,b)=>tierSort(a.tier)-tierSort(b.tier));
    const cantrips=N.SPELLS.filter(s=>s.school===sch&&s.tier==="C");
    if(!spells.length&&!cantrips.length)return;
    const sec=el("div","mts");
    sec.innerHTML=`<div class="panel-title" style="color:${schoolColor(sch)}">${sch} Spells</div>`;
    [...cantrips,...spells].forEach(sp=>{
      const known=sp.tier==="C"||tier>=+sp.tier;
      const card=el("div","act-card");
      card.style.opacity=known?"1":".55";
      card.innerHTML=`<div class="ac-t"><b>${esc(sp.name)}</b><span class="badge" style="color:${schoolColor(sp.school)};border-color:${schoolColor(sp.school)}66">${tierLabel(sp.tier)}</span></div>
        <div class="ac-meta">${sp.actions} action${sp.actions==="1"?"":"s"}${sp.range&&sp.range!=="—"?` &middot; ${esc(sp.range)}`:""}${sp.target?` &middot; ${esc(sp.target)}`:""}${sp.damage&&sp.damage!=="—"?" &middot;":""} <span class="t-gold">${sp.damage&&sp.damage!=="—"?esc(sp.damage):""}</span>${known?"":" &middot; locked"}</div>
        <div class="ac-d">${sp.text}${sp.upcast?` <span class="hl">Upcast: ${esc(sp.upcast)}</span>`:""}</div>`;
      sec.appendChild(card);
    });
    tp.appendChild(sec);
  });
  /* utility spells known */
  const utils=(c.utilities||[]).map(u=>N.UTILITY_SPELLS.find(x=>x.name===u)).filter(Boolean);
  if(utils.length){
    const sec=el("div","mts");
    sec.innerHTML=`<div class="panel-title" style="color:var(--utility)">Utility Spells Known</div>`;
    utils.forEach(u=>{const card=el("div","act-card");
      card.innerHTML=`<div class="ac-t"><b>${esc(u.name)}</b>${schoolBadge(u.school)}</div><div class="ac-d">${esc(u.text)}</div>`;sec.appendChild(card)});
    tp.appendChild(sec);
  }
}

/* ---- sheet: INVENTORY tab ---- */
function sheetInventory(tp,c,d){
  const q=(S.ui.invQ||"").toLowerCase();
  const items=(c.inventory||[]).filter(it=>!q||it.name.toLowerCase().includes(q));
  const used=d.slotsUsed,max=d.slotsMax;
  let html=`<div class="inv-tools">
    <div class="searchwrap">${ICONS.search}<input class="input" id="invQ" placeholder="Search inventory&hellip;" value="${esc(S.ui.invQ||"")}"></div>
    <button class="btn brass sm" id="invAdd">${ICONS.plus} Add Item</button>
    <button class="btn ghost sm" id="invComp">Browse Compendium</button>
  </div>
  <div class="enc-cap"><span><b>Encumbrance</b> &middot; ${used}/${max} slots (10+STR)</span>
    <span class="${used>=max?"t-red":""}">${used>=max?"OVERENCUMBERED":used>=max*0.8?"Heavy load":""}</span></div>
  <div class="enc-bar mbs"><i style="width:${Math.min(100,used/max*100)}%"></i></div>
  <div class="tblwrap"><table class="inv-tbl">
    <thead><tr><th></th><th>Item</th><th class="hide-sm">Detail</th><th class="num">Slots</th><th class="num">Qty</th><th class="num">Value</th><th></th></tr></thead>
    <tbody id="invBody">
    ${items.length?items.map((it,i)=>`<tr>
      <td><span class="equip-cb ${it.equipped?"on":""}" data-eq="${i}" title="${it.equipped?"Unequip":"Equip"}">${it.equipped?"&#10003;":""}</span></td>
      <td class="it-name">${esc(it.name)}${it.cat?`<small>${esc(it.cat)}</small>`:""}</td>
      <td class="hide-sm" style="color:var(--tx3)">${esc([it.damage,it.armor,it.propsText||it.props&&(Array.isArray(it.props)?it.props.join(", "):it.props)].filter(Boolean).join(" &middot; ")||"—")}</td>
      <td class="num">${(it.slots||1)*(it.qty||1)}</td>
      <td class="num">${it.qty||1}</td>
      <td class="num" style="color:var(--brass2)">${it.cost?esc(String(it.cost).includes("gp")||String(it.cost).includes("sp")?it.cost:it.cost+" gp"):"—"}</td>
      <td><span class="flex gap" style="gap:4px;justify-content:flex-end">
        <button class="iconbtn" data-qty="${i}" data-d="1" title="+1">&plus;</button>
        <button class="iconbtn" data-qty="${i}" data-d="-1" title="&minus;1">&minus;</button>
        <button class="iconbtn" data-del="${i}" title="Remove">${ICONS.trash}</button></span></td>
    </tr>`).join(""):`<tr><td colspan="7" class="empty">No items${q?" matching \u201c"+esc(S.ui.invQ)+"\u201d":""}.</td></tr>`}
    </tbody></table></div>
  <div class="flex between mt">
    <span class="gold-tag"><span class="coin"></span> ${gp(c.gold)}</span>
    <span class="flex gap" style="gap:6px">
      <button class="iconbtn" id="goldM" title="&minus;10 gp">&minus;</button>
      <button class="iconbtn" id="goldP" title="+10 gp">&plus;</button>
    </span>
  </div>`;
  tp.innerHTML=html;
  const qi=tp.querySelector("#invQ");
  qi.oninput=()=>{S.ui.invQ=qi.value;const tab=tp;renderSheetTabOnly()};
  tp.querySelector("#invAdd").onclick=()=>openAddItem(c);
  tp.querySelector("#invComp").onclick=()=>go("compendium",{tab:"equipment"});
  tp.querySelector("#goldM").onclick=()=>{c.gold=Math.max(0,(c.gold||0)-10);save();renderSheetTabOnly()};
  tp.querySelector("#goldP").onclick=()=>{c.gold=(c.gold||0)+10;save();renderSheetTabOnly()};
  tp.querySelectorAll("[data-eq]").forEach(cb=>cb.onclick=()=>{const it=items[+cb.dataset.eq];it.equipped=!it.equipped;save();renderSheetTabOnly()});
  tp.querySelectorAll("[data-qty]").forEach(b=>b.onclick=()=>{const it=items[+b.dataset.qty];it.qty=Math.max(1,(it.qty||1)+(+b.dataset.d));save();renderSheetTabOnly()});
  tp.querySelectorAll("[data-del]").forEach(b=>b.onclick=()=>{const idx=(c.inventory||[]).indexOf(items[+b.dataset.del]);if(idx>-1){c.inventory.splice(idx,1);save();renderSheetTabOnly()}});
}
function renderSheetTabOnly(){
  const v=$("#view");v.innerHTML="";
  V.sheet(v);
}

/* ---- sheet: FEATURES tab ---- */
function sheetFeatures(tp,c,d){
  const cl=cobj(c.class);
  const feats=featuresTo(c,c.level);
  /* ability lists referenced by this class */
  const lists={};
  cl.abilities.forEach(a=>{(lists[a.list]=lists[a.list]||[]).push(a)});
  let html=`<div class="fchips">
    <span class="chip on">All Levels</span>
    <span class="chip">Level ${c.level}</span>
    <span class="chip">Subclass</span>
    <span class="chip">Ability Lists</span>
  </div>`;
  tp.innerHTML=html;
  /* gained features (current + history) */
  const box=el("div");
  box.innerHTML=`<div class="panel-title">Class Features &middot; Levels 1&ndash;${c.level}</div>`;
  feats.forEach(f=>{
    const fe=el("div","feat"+(f.lvl===c.level?" red":""));
    fe.innerHTML=`<div class="f-name"><span>${esc(f.text.split(".")[0])}</span><span class="lvl-t">Level ${f.lvl}${f.sub?" &middot; subclass":""}</span></div>
      <div class="f-text">${esc(f.text)}</div>`;
    box.appendChild(fe);
  });
  tp.appendChild(box);
  /* ability lists */
  const lbox=el("div","mt");
  lbox.innerHTML=`<div class="panel-title">${esc(cl.name)} Ability Lists <span class="ph-r">choose on level-up &middot; ${esc(cl.retrain.split(".")[0])}</span></div>`;
  Object.entries(lists).forEach(([list,arr])=>{
    const lb=el("div","panel mbs");
    lb.innerHTML=`<div class="panel-title">${esc(list)} <span class="ph-r">${arr.length} abilities</span></div>`;
    arr.forEach(a=>{lb.innerHTML+=`<div class="feat"><div class="f-name">${esc(a.name)}</div><div class="f-text">${esc(a.text)}</div></div>`});
    lbox.appendChild(lb);
  });
  tp.appendChild(lbox);
  /* next level preview */
  if(c.level<20){
    const next=cl.progression[c.level+1]||[];
    const nx=el("div","panel accent mt");
    nx.innerHTML=`<div class="panel-title">Next Level &middot; ${c.level+1}</div>`+
      next.map(f=>`<div class="feat red"><div class="f-text">${esc(f)}</div></div>`).join("");
    tp.appendChild(nx);
  }
}

/* ---- sheet: BACKGROUND tab ---- */
function sheetBackground(tp,c,d){
  const a=aobj(c.ancestry);const b=bobj(c.background);const cl=cobj(c.class);
  tp.innerHTML=`
    <div class="feat"><div class="f-name">${esc(a?a.name:"")} <span class="lvl-t">Ancestry &middot; ${a?a.size:""} &middot; ${a?a.type:""}</span></div>
      <div class="f-text">${esc(a?a.flavor:"")}<br><br><b class="t-gold">${esc(a?a.trait.name:"")}</b> ${esc(a?a.trait.text:"")}</div></div>
    <div class="feat"><div class="f-name">${esc(b?b.name:"")} <span class="lvl-t">Background</span></div>
      <div class="f-text">${esc(b?b.feature:"")}</div></div>
    <div class="feat"><div class="f-name">${esc(cl.name)} <span class="lvl-t">Class</span></div>
      <div class="f-text">${esc(cl.intro)}</div></div>
    ${c.subclass?`<div class="feat red"><div class="f-name">${esc(c.subclass)} <span class="lvl-t">Subclass</span></div>
      <div class="f-text">${esc((cl.subclasses.find(s=>s.name===c.subclass)||{}).desc||"")}</div></div>`:""}
    <div class="kv"><span class="k">Motivation</span><span class="v">${esc(c.motivation)||"—"}</span></div>
    <div class="kv"><span class="k">Height</span><span class="v">${esc(c.height)||"—"}</span></div>
    <div class="kv"><span class="k">Weight</span><span class="v">${esc(c.weight)||"—"}</span></div>
    <div class="kv"><span class="k">Languages</span><span class="v">${d.langs.join(", ")}</span></div>
    <div class="kv"><span class="k">Languages available</span><span class="v">${d.langSlots} (1 per +INT)</span></div>`;
}

/* ---- sheet: NOTES tab ---- */
function sheetNotes(tp,c){
  tp.innerHTML=`<label>Notes, allies, enemies, loot log, session journal&hellip;</label>
    <textarea class="input" id="notesArea" style="min-height:280px" placeholder="The innkeeper at Boar's Rest owes us 40 gp&hellip;">${esc(c.notes||"")}</textarea>`;
  tp.querySelector("#notesArea").oninput=e=>{c.notes=e.target.value;save()};
}

/* ---------- roll modal ---------- */
function showRollModal(title,expr,res){
  if(!res){toast("Couldn't parse that expression.");return}
  const diceHtml=res.dice.map(d=>`<span class="die ${d.primary?"primary":""} ${d.exploded?"exploded":""}">${d.v}</span>`).join("");
  modal(`<h3>${esc(title)}</h3>
    <div class="dice-stage" style="margin-bottom:12px">
      <div class="d-total ${res.miss?"miss":res.crit?"crit":""}">${res.total}</div>
      <div class="d-expr">${esc(expr)}${res.mod?` &middot; mod ${res.mod>0?"+":""}${res.mod}`:""}</div>
      <div class="d-dice">${diceHtml}</div>
    </div>
    <div class="small muted">
      ${res.miss?"<b class='t-red'>MISS — nat 1 on the Primary Die.</b>":res.crit?"<b class='t-gold'>CRITICAL HIT! The Primary Die exploded — keep rolling on maxes. Crits ignore monster armor.</b>":"Primary Die = "+res.primary+". Max ("+res.sides+") = exploding crit; 1 = miss."}
    </div>
    <div class="flex gap mt"><button class="btn red sm" id="rollAgain">Roll Again</button>
    <button class="btn ghost sm" onclick="document.getElementById('modalBg').classList.remove('on')">Close</button></div>`);
  $("#rollAgain").onclick=async()=>{const r2=await rollExpr(expr,res._c||cur()||{stats:{}},res._opts||{});showRollModal(title,expr,r2)};
}
function openAddItem(c){
  modal(`<h3>Add Item</h3>
  <div class="field"><label>Name</label><input class="input" id="iName" placeholder="e.g. Healing Potion"></div>
  <div class="flex gap" style="gap:10px">
    <div class="field" style="flex:1"><label>Category</label><select id="iCat">
      ${["Weapon","Armor","Shield","Cloth","Leather","Mail","Plate","Consumable","Tool","Misc","Treasure","Magic"].map(x=>`<option>${x}</option>`).join("")}</select></div>
    <div class="field" style="width:90px"><label>Slots</label><input class="input" id="iSlots" type="number" step="0.25" value="1"></div>
    <div class="field" style="width:100px"><label>Cost (gp)</label><input class="input" id="iCost" type="number" value="0"></div>
  </div>
  <div class="flex gap" style="gap:10px">
    <div class="field" style="flex:1"><label>Damage / Armor</label><input class="input" id="iDmg" placeholder="1d8+STR or 9+DEX (max 2)"></div>
    <div class="field" style="flex:1"><label>Properties</label><input class="input" id="iProps" placeholder="2-handed, Reach 2"></div>
  </div>
  <div class="flex gap"><button class="btn brass" id="iAdd">Add to Inventory</button><button class="btn ghost" onclick="document.getElementById('modalBg').classList.remove('on')">Cancel</button></div>`);
  $("#iAdd").onclick=()=>{
    const it={name:$("#iName").value||"Item",cat:$("#iCat").value,slots:parseFloat($("#iSlots").value)||1,
      cost:+$("#iCost").value||0,equipped:false,qty:1};
    const dmg=$("#iDmg").value.trim(),props=$("#iProps").value.trim();
    if(dmg){if(["Armor","Shield","Cloth","Leather","Mail","Plate"].includes(it.cat))it.armor=dmg;else it.damage=dmg}
    if(props)it.props=props.split(",").map(s=>s.trim());
    c.inventory=c.inventory||[];c.inventory.push(it);save();closeModal();renderSheetTabOnly();
    toast(it.name+" added.")};
}
function exportChar(c){
  const blob=new Blob([JSON.stringify(c,null,2)],{type:"application/json"});
  const a=document.createElement("a");a.href=URL.createObjectURL(blob);
  a.download=(c.name||"hero").replace(/[^a-z0-9]+/gi,"-").toLowerCase()+".json";a.click();toast("Hero exported.")}

/* =====================================================================
   BUILDER
   ===================================================================== */
const STEPS=["Class","Ancestry","Background","Stats","Skills","Details","Gear","Review"];
function blankDraft(){return{
  name:"",class:"berserker",ancestry:"human",background:"retired",
  subclass:"",level:1,motivation:"",height:"",weight:"",
  statArray:"standard",stats:{STR:2,DEX:2,INT:0,WIL:-1},statsManual:false,
  skills:{},languages:[],utilities:[],
  equipmentFromGear:true,inventory:null,gold:50,step:1
}}
function ensureDraft(){if(!S.builder)S.builder=blankDraft();
  if(!S.builder.stats)S.builder.stats={STR:2,DEX:2,INT:0,WIL:-1}}
function autoStats(b){
  const cl=cobj(b.class);const arr=N.STAT_ARRAYS.find(a=>a.key===b.statArray);
  const sorted=[...arr.values].sort((x,y)=>y-x);
  const keys=cl.keyStats;const rest=["STR","DEX","INT","WIL"].filter(s=>!keys.includes(s));
  keys.forEach((k,i)=>b.stats[k]=sorted[i]);
  rest.forEach((k,i)=>b.stats[k]=sorted[keys.length+i]);
}
function gearListFor(b){
  const cl=cobj(b.class);
  // which categories this class can equip
  const canArmor=cl.armor!=="None";
  const armorCats={"Cloth":true,"Leather":true,"Mail":true,"Plate":true};
  return cl.startGear.map(g=>{
    const all=[...N.WEAPONS_MELEE.map(w=>({...w,cat:"Weapon"})),...N.WEAPONS_RANGED.map(w=>({...w,cat:"Weapon"})),...N.ARMOR.map(a=>({...a})),...N.GEAR.map(g2=>({...g2}))];
    const m=all.find(x=>x.name.toLowerCase()===g.toLowerCase());
    if(m){
      const cat=m.cat||(m.armor?(String(m.armor)[0]==="+"?"Shield":"Armor"):"Misc");
      // auto-equip: body armor (if class wears armor) and shields
      const autoEq=(canArmor&&armorCats[cat]===true)||cat==="Shield";
      const base={name:m.name,cat,slots:m.slots||1,cost:typeof m.cost==="number"?m.cost:0,equipped:!!autoEq,qty:1};
      if(m.damage){base.damage=m.damage;base.type=m.type;base.props=m.props}
      if(m.armor)base.armor=m.armor;
      if(m.props&&typeof m.props==="string")base.propsText=m.props;
      return base;
    }
    return {name:g,cat:"Misc",slots:1,cost:0,equipped:false,qty:1};
  });
}

V.builder=function(v){
  ensureDraft();const b=S.builder;
  /* head */
  v.innerHTML=`<div class="panel mbs" style="padding:18px 20px">
    <h1>Character Builder</h1>
    <p class="muted small" style="margin:0">Nimble 2 creation: choose a class, ancestry, background &amp; stats, place skills, take gear or gold. Everything auto-saves as a draft on this device.</p>
  </div>`;
  /* wizard steps */
  const ws=el("div","wiz-steps");
  STEPS.forEach((label,i)=>{
    const n=i+1;
    const s=el("div","wstep"+(b.step===n?" on":"")+(b.step>n?" done":""));
    s.innerHTML=`<span class="ws-n">${b.step>n?"&#10003;":n}</span><span class="ws-l">${label}</span>`;
    s.onclick=()=>{b.step=n;saveDraft();render()};
    ws.appendChild(s);
  });
  v.appendChild(ws);

  const wrap=el("div","build-grid");
  const main=el("div");const side=el("div","preview");
  wrap.append(main,side);v.appendChild(wrap);

  /* step content */
  switch(b.step){
    case 1:bClass(main,b);break;
    case 2:bAncestry(main,b);break;
    case 3:bBackground(main,b);break;
    case 4:bStats(main,b);break;
    case 5:bSkills(main,b);break;
    case 6:bDetails(main,b);break;
    case 7:bGear(main,b);break;
    case 8:bReview(main,b);break;
  }
  /* preview rail */
  renderPreview(side,b);
};

function bClass(p,b){
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 1 &middot; Choose Your Class <span class="ph-r">largest impact on play</span></div></div>`;
  const grid=el("div","opt-grid");
  allClasses().forEach(ck=>{
    const c=CL[ck.key];
    const sel=b.class===ck.key;
    const card=el("button","opt"+(sel?" sel":""));
    card.innerHTML=`
      <div class="o-name">${ICONS[c.icon]||""} ${esc(c.name)}</div>
      <div class="o-sub">${esc(c.tagline)}</div>
      <div class="o-meta">
        <span class="badge">KEY ${c.keyStats.join("/")}</span>
        <span class="badge">d${c.hitDie} HD</span>
        <span class="badge">HP ${c.startHP}</span>
        <span class="badge red">Saves ${c.saves.adv}+ / ${c.saves.dis}&minus;</span>
        <span class="badge brass">${"&#9670;".repeat(c.complexity)}<span style="opacity:.35">${"&#9670;".repeat(3-c.complexity)}</span></span>
      </div>
      <div class="o-foot">Armor: ${esc(c.armor)} &middot; Weapons: ${esc(c.weapons)}</div>`;
    card.onclick=()=>{b.class=ck.key;
      if(b.level>=3&&!b.subclass)b.subclass=c.subclasses[0].name;
      if(!b.statsManual)autoStats(b);
      saveDraft();render()};
    grid.appendChild(card);
  });
  p.appendChild(grid);
  const cl=cobj(b.class);
  const info=el("div","panel mt");
  info.innerHTML=`<div class="panel-title">${esc(cl.name)} <span class="ph-r">level 1 preview</span></div>
    <div class="small muted" style="margin-bottom:8px">${esc(cl.intro)}</div>
    ${(cl.progression[1]||[]).map(f=>`<div class="feat"><div class="f-name">${esc(f.split(".")[0])}</div><div class="f-text">${esc(f)}</div></div>`).join("")}
    <div class="small muted mt">${esc(cl.retrain)}</div>`;
  p.appendChild(info);
}

function bAncestry(p,b){
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 2 &middot; Choose Your Ancestry <span class="ph-r">flavor is free &mdash; reskin with GM approval</span></div></div>`;
  const flt=el("div","flex gap wrap mbs");
  [["all","All"],["common","Common"],["exotic","Exotic"]].forEach(([k,l])=>{
    const ch=el("span","chip"+((b._ancF||"all")===k?" on":""));ch.textContent=l;
    ch.onclick=()=>{b._ancF=k;saveDraft();render()};flt.appendChild(ch)});
  p.appendChild(flt);
  const grid=el("div","opt-grid");
  N.ANCESTRIES.filter(a=>(b._ancF||"all")==="all"||a.type===b._ancF).forEach(a=>{
    const sel=b.ancestry===a.key;
    const card=el("button","opt"+(sel?" sel":""));
    card.innerHTML=`<div class="o-name">${esc(a.name)}</div>
      <div class="o-sub">${esc(a.flavor)}</div>
      <div class="o-meta"><span class="badge">${a.size}</span><span class="badge ${a.type==="common"?"brass":"red"}">${a.type}</span>
      ${a.language?`<span class="badge">Lang: ${esc(a.language)}</span>`:""}</div>
      <div class="o-foot"><b class="t-gold">${esc(a.trait.name)}</b> &middot; ${esc(a.trait.text)}</div>`;
    card.onclick=()=>{b.ancestry=a.key;saveDraft();render()};
    grid.appendChild(card);
  });
  p.appendChild(grid);
}

function bBackground(p,b){
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 3 &middot; Choose Your Background <span class="ph-r">who you were before adventuring</span></div></div>`;
  const grid=el("div","opt-grid");
  N.BACKGROUNDS.forEach(bg=>{
    const sel=b.background===bg.key;
    const card=el("button","opt"+(sel?" sel":""));
    card.innerHTML=`<div class="o-name">${esc(bg.name)}</div><div class="o-sub">${esc(bg.feature)}</div>`;
    card.onclick=()=>{b.background=bg.key;saveDraft();render()};
    grid.appendChild(card);
  });
  p.appendChild(grid);
}

function bStats(p,b){
  const cl=cobj(b.class);
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 4 &middot; Stats &amp; Saves <span class="ph-r">place high numbers in KEY stats</span></div>
    <div class="small muted">A stat before a die = number of dice rolled (<b>WIL d8</b> with WIL +2 &rarr; <b>2d8</b>). Max +5. Saves: 1 advantaged (+), 1 disadvantaged (&minus;), 2 neutral.</div>
    <div class="flex gap wrap mts">${N.STAT_ARRAYS.map(sa=>{
      const on=b.statArray===sa.key;
      return `<span class="chip ${on?"on":""}" data-arr="${sa.key}"><b>${sa.name}</b> &middot; ${sa.values.map(fmt).join(", ")} — ${sa.desc}</span>`}).join("")}</div>
  </div>`;
  p.querySelectorAll("[data-arr]").forEach(ch=>ch.onclick=()=>{
    b.statArray=ch.dataset.arr;autoStats(b);b.statsManual=false;saveDraft();render()});
  const sg=el("div","statgrid");
  N.STATS.forEach(s=>{
    const isKey=cl.keyStats.includes(s.key);
    const box=el("div","statbox"+(isKey?" key":""));box.style.setProperty("--sc",`var(--${s.color})`);
    box.innerHTML=`<span class="sb-bar"></span>
      <div><div class="sb-name t-${s.color.toLowerCase()}">${s.key}</div>${isKey?'<div class="sb-key" style="color:var(--'+s.color+')">&#9670; KEY</div>':""}</div>
      <div class="sb-val">${fmt(b.stats[s.key])}</div>
      <div class="sb-btns"><button data-st="${s.key}" data-d="1">+</button><button data-st="${s.key}" data-d="-1">&minus;</button></div>`;
    box.querySelectorAll("[data-st]").forEach(bt=>bt.onclick=()=>{adjustStat(b,bt.dataset.st,+bt.dataset.d)});
    sg.appendChild(box);
  });
  p.appendChild(sg);
  /* saves preview */
  const sv=savesMap({...b,level:b.level});
  const svp=el("div","panel mt");
  svp.innerHTML=`<div class="panel-title">Saves (from ${esc(cl.name)})</div>
    <div class="flex gap wrap">${N.STATS.map(s=>{const m=sv[s.key];
      return `<span class="badge ${m==="adv"?"green":m==="dis"?"red":""}">${s.key} ${m==="adv"?"+ advantage":m==="dis"?"&minus; disadvantage":"neutral"}</span>`}).join("")}</div>`;
  p.appendChild(svp);
}
function adjustStat(b,st,dir){
  const arr=N.STAT_ARRAYS.find(a=>a.key===b.statArray);
  const pool=arr.values.slice();
  const others=Object.entries(b.stats).filter(([k])=>k!==st).map(([,v])=>v);
  const avail={};pool.forEach(v=>avail[v]=(avail[v]||0)+1);others.forEach(v=>avail[v]=(avail[v]||0)-1);
  const want=b.stats[st]+dir;
  if(avail[want]>0){b.stats[st]=want;b.statsManual=true;saveDraft();render()}
  else toast("That value isn't available in this array.");
}

function bSkills(p,b){
  const total=skillPointsTotal(b);const spent=Object.values(b.skills||{}).reduce((a,x)=>a+(x||0),0);
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 5 &middot; Skills <span class="ph-r">${spent}/${total} points placed</span></div>
    <div class="small muted">Each skill starts equal to its stat. Place <b>4</b> points (max +12 per skill). Ancestry bonuses are added automatically.</div></div>`;
  const wrap=el("div","sk-alloc");
  N.SKILLS.forEach(sk=>{
    const base=stat(b,sk.stat);const alloc=b.skills[sk.key]||0;
    const tot=skillBonus(b,sk.key);
    const row=el("div","skarow");row.style.setProperty("--sc",`var(--${sk.stat.toLowerCase()})`);
    row.innerHTML=`<span class="ska-bar"></span>
      <span class="ska-name">${sk.name}<small>${sk.stat} ${fmt(base)} base &middot; ${esc(sk.desc.slice(0,44))}&hellip;</small></span>
      <button class="ska-btn" data-sk="${sk.key}" data-d="-1" ${alloc<=0?"disabled":""}>&minus;</button>
      <span class="ska-pts">${alloc?fmt(alloc):"&middot;"}</span>
      <button class="ska-btn" data-sk="${sk.key}" data-d="1" ${spent>=total?"disabled":""}>+</button>
      <span class="ska-val">${fmt(tot)}</span>`;
    row.querySelectorAll("[data-sk]").forEach(bt=>bt.onclick=()=>{
      const k=bt.dataset.sk,d=bt.dataset.d;
      if(d==="1"&&spent<total)b.skills[k]=(b.skills[k]||0)+1;
      if(d==="-1"&&(b.skills[k]||0)>0)b.skills[k]--;
      saveDraft();render()});
    wrap.appendChild(row);
  });
  p.appendChild(wrap);
}

function bDetails(p,b){
  const cl=cobj(b.class);
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 6 &middot; Identity</div></div>`;
  const f=el("div","panel");
  f.innerHTML=`
    <div class="field"><label>Hero Name</label><input class="input" id="dName" value="${esc(b.name)}" placeholder="Ragnar the Unbroken"></div>
    <div class="flex gap" style="gap:10px;flex-wrap:wrap">
      <div class="field" style="flex:1;min-width:130px"><label>Starting Level</label>
        <select id="dLvl">${Array.from({length:20},(_,i)=>`<option value="${i+1}" ${b.level===i+1?"selected":""}>Level ${i+1}</option>`).join("")}</select></div>
      <div class="field" style="flex:1;min-width:130px"><label>Height</label><input class="input" id="dH" value="${esc(b.height)}" placeholder="6'1&quot; / 185 cm"></div>
      <div class="field" style="flex:1;min-width:130px"><label>Weight</label><input class="input" id="dW" value="${esc(b.weight)}" placeholder="180 lb / 82 kg"></div>
    </div>
    <div class="field"><label>Adventuring Motivation</label>
      <select id="dM"><option value="">— Choose (or write in Notes) —</option>${N.MOTIVATIONS.map(m=>`<option ${b.motivation===m?"selected":""}>${esc(m)}</option>`).join("")}</select></div>`;
  p.appendChild(f);
  f.querySelector("#dName").oninput=e=>{b.name=e.target.value;saveDraft()};
  f.querySelector("#dLvl").onchange=e=>{b.level=+e.target.value;if(b.level>=3&&!b.subclass)b.subclass=cobj(b.class).subclasses[0].name;saveDraft();render()};
  f.querySelector("#dH").oninput=e=>{b.height=e.target.value;saveDraft()};
  f.querySelector("#dW").oninput=e=>{b.weight=e.target.value;saveDraft()};
  f.querySelector("#dM").onchange=e=>{b.motivation=e.target.value;saveDraft()};
  /* subclass at 3+ */
  if(b.level>=3){
    const sub=el("div","panel mt");
    sub.innerHTML=`<div class="panel-title">Subclass &middot; ${esc(cl.name)}</div>
      <div class="opt-grid" style="grid-template-columns:repeat(auto-fill,minmax(220px,1fr))">
      ${cl.subclasses.map(s=>`<button class="opt ${b.subclass===s.name?"sel":""}" data-sub="${esc(s.name)}">
        <div class="o-name" style="font-size:.95rem">${esc(s.name)}</div>
        <div class="o-sub">${esc(s.desc)}</div>
        ${s.story?'<span class="badge red mt" style="align-self:flex-start">Story subclass</span>':""}
      </button>`).join("")}</div>`;
    p.appendChild(sub);
    sub.querySelectorAll("[data-sub]").forEach(bt=>bt.onclick=()=>{b.subclass=bt.dataset.sub;saveDraft();render()});
  }
  /* languages */
  const lb=langSlots(b);
  const lbox=el("div","panel mt");
  lbox.innerHTML=`<div class="panel-title">Languages <span class="ph-r">Common + ${lb} more (per +INT)</span></div>
    <div class="flex gap wrap">${N.LANGUAGES.map(l=>{
      const on=(b.languages||[]).includes(l);
      return `<span class="chip ${on?"on":""}" data-l="${l}">${l}</span>`}).join("")}</div>`;
  p.appendChild(lbox);
  lbox.querySelectorAll("[data-l]").forEach(ch=>ch.onclick=()=>{
    const l=ch.dataset.l;b.languages=b.languages||[];
    if(b.languages.includes(l))b.languages=b.languages.filter(x=>x!==l);
    else if(b.languages.length<lb)b.languages.push(l);
    else toast(`Only ${lb} bonus languages (INT ${fmt(stat(b,"INT"))}).`);
    saveDraft();render()});
  /* utility spells (if class grants) */
  const clm=cobj(b.class);
  if(clm.mana&&(b.level>=3)){
    const ubox=el("div","panel mt");
    ubox.innerHTML=`<div class="panel-title">Utility Spells <span class="ph-r">learned via class features</span></div>
      <div class="small muted mbs">Your class grants Utility spells at certain levels (see Features tab after creation). Pick any you've already unlocked:</div>
      <div class="flex gap wrap">${N.UTILITY_SPELLS.map(u=>{
        const on=(b.utilities||[]).includes(u.name);
        return `<span class="chip ${on?"on":""}" data-u="${esc(u.name)}" style="color:${schoolColor(u.school)}">${esc(u.name)}</span>`}).join("")}</div>`;
    p.appendChild(ubox);
    ubox.querySelectorAll("[data-u]").forEach(ch=>ch.onclick=()=>{
      const u=ch.dataset.u;b.utilities=b.utilities||[];
      if(b.utilities.includes(u))b.utilities=b.utilities.filter(x=>x!==u);
      else b.utilities.push(u);
      saveDraft();render()});
  }
}

function bGear(p,b){
  const cl=cobj(b.class);
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 7 &middot; Equipment <span class="ph-r">class gear OR ${50*b.level} gp</span></div>
  <div class="small muted">Heroes start with their class &amp; background equipment <b>OR</b> 50 gp &times; starting level to buy their own. Slots: <b>10+STR</b> (${10+stat(b,"STR")}).</div></div>`;
  const flt=el("div","flex gap wrap mbs");
  flt.innerHTML=`<span class="chip ${b.equipmentFromGear?"on":""}" id="gGear">Take Class Starting Gear</span>
    <span class="chip ${!b.equipmentFromGear?"on":""}" id="gGold">Take ${50*b.level} gp</span>`;
  p.appendChild(flt);
  flt.querySelector("#gGear").onclick=()=>{b.equipmentFromGear=true;b.gold=50*b.level;saveDraft();render()};
  flt.querySelector("#gGold").onclick=()=>{b.equipmentFromGear=false;b.inventory=[];b.gold=50*b.level;saveDraft();render()};
  if(b.equipmentFromGear){
    b.inventory=gearListFor(b);b.gold=50*b.level;
    const items=b.inventory;
    const card=el("div","panel");
    card.innerHTML=`<div class="panel-title">${esc(cl.name)} Starting Gear</div>
      <div class="tblwrap"><table class="inv-tbl"><thead><tr><th></th><th>Item</th><th class="hide-sm">Detail</th><th class="num">Slots</th></tr></thead>
      <tbody>${items.map((it,i)=>`<tr>
        <td><span class="equip-cb ${it.equipped?"on":""}" data-eq="${i}"></span></td>
        <td class="it-name">${esc(it.name)}<small>${esc(it.cat)}</small></td>
        <td class="hide-sm" style="color:var(--tx3)">${esc([it.damage,it.armor,it.props&&it.props.join(", ")].filter(Boolean).join(" &middot; ")||"—")}</td>
        <td class="num">${it.slots}</td></tr>`).join("")}</tbody></table></div>
      <div class="flex between mt"><span class="muted small">Plus starting gold:</span><span class="gold-tag"><span class="coin"></span> ${gp(b.gold)}</span></div>`;
    p.appendChild(card);
    card.querySelectorAll("[data-eq]").forEach(cb=>cb.onclick=()=>{const it=items[+cb.dataset.eq];
      if(["Weapon","Armor","Shield","Cloth","Leather","Mail","Plate"].includes(it.cat))it.equipped=!it.equipped;
      else toast("Only weapons/armor/shields equip.");saveDraft();render()});
  }else{
    const card=el("div","panel");
    card.innerHTML=`<div class="panel-title">Starting Wealth</div>
      <div class="flex between center"><span class="muted">Gold to spend</span><span class="gold-tag"><span class="coin"></span> ${gp(b.gold)}</span></div>
      <div class="small muted mt">Add items after creation from the sheet's Inventory tab, or browse the Compendium. 1 slot = 1-handed weapon / shield / worn armor / stack of javelins / 500 gp / 2 potions.</div>`;
    p.appendChild(card);
  }
}

function bReview(p,b){
  const cl=cobj(b.class);const a=aobj(b.ancestry);const bg=bobj(b.background);const d=derive(b);
  const inv=b.inventory||[];
  p.innerHTML=`<div class="panel mbs"><div class="panel-title">Step 8 &middot; Review &amp; Forge</div></div>
  <div class="panel">
    <div class="flex gap center mb" style="gap:14px">
      <div class="pv-portrait">${esc((b.name||"?")[0].toUpperCase())}</div>
      <div><h2 style="margin:0">${esc(b.name)||"Unnamed Hero"}</h2>
      <div class="muted small">Level ${b.level} ${esc(cl.name)}${b.subclass?" &middot; "+esc(b.subclass):""} &middot; ${esc(a.name)} &middot; ${esc(bg.name)}</div></div>
    </div>
    <div class="statgrid mbs">${N.STATS.map(s=>{const isKey=cl.keyStats.includes(s.key);
      return `<div class="statbox ${isKey?"key":""}" style="--sc:var(--${s.color})"><span class="sb-bar"></span>
        <div><div class="sb-name t-${s.color.toLowerCase()}">${s.key}</div>${isKey?'<div class="sb-key">&#9670; KEY</div>':""}</div>
        <div class="sb-val">${fmt(b.stats[s.key])}</div></div>`}).join("")}</div>
    <div class="kv"><span class="k">Max HP</span><span class="v">${d.hpMax} (${cl.startHP} at L1)</span></div>
    <div class="kv"><span class="k">Hit Die</span><span class="v">d${d.hdSize} &times; ${d.hdMax}</span></div>
    <div class="kv"><span class="k">Armor</span><span class="v">${d.armor.val} (${esc(d.armor.src)})</span></div>
    <div class="kv"><span class="k">Initiative / Speed</span><span class="v">${fmt(d.initiative)} / ${d.speed}</span></div>
    <div class="kv"><span class="k">Saves</span><span class="v">${cl.saves.adv}+ &middot; ${cl.saves.dis}&minus;</span></div>
    ${d.manaMax?`<div class="kv"><span class="k">Mana (L2+)</span><span class="v">${d.manaMax} &middot; ${esc(cl.mana.formula)}</span></div>`:""}
    <div class="kv"><span class="k">Wounds max</span><span class="v">${d.woundsMax}</span></div>
    <div class="kv"><span class="k">Gear</span><span class="v small">${inv.length?esc(inv.map(i=>i.name).join(", ")):"none (took gold)"}</span></div>
    <div class="kv"><span class="k">Gold</span><span class="v">${gp(b.gold)}</span></div>
    <div class="flex gap mt" style="justify-content:flex-end">
      <button class="btn red" id="forge">${ICONS.up} Forge Hero</button>
    </div>
  </div>`;
  p.querySelector("#forge").onclick=finalizeHero;
}

function renderPreview(side,b){
  const cl=cobj(b.class);const a=aobj(b.ancestry);const d=derive(b);
  side.innerHTML=`
    <div class="panel">
      <div class="pv-head">
        <div class="pv-portrait">${esc((b.name||"?")[0].toUpperCase())}</div>
        <div><h3>${esc(b.name)||"Unnamed"}</h3><div class="sub">Lv ${b.level} ${esc(cl.name)}</div></div>
      </div>
      <div class="kv"><span class="k">Ancestry</span><span class="v">${esc(a.name)}</span></div>
      <div class="kv"><span class="k">KEY stats</span><span class="v">${cl.keyStats.join(" / ")}</span></div>
      <div class="kv"><span class="k">Max HP</span><span class="v">${d.hpMax}</span></div>
      <div class="kv"><span class="k">Hit Die</span><span class="v">d${d.hdSize} &times; ${d.hdMax}</span></div>
      <div class="kv"><span class="k">Armor</span><span class="v">${d.armor.val} <span class="muted small">(${esc(d.armor.src)})</span></span></div>
      <div class="kv"><span class="k">Initiative</span><span class="v">${fmt(d.initiative)}</span></div>
      <div class="kv"><span class="k">Speed</span><span class="v">${d.speed}</span></div>
      ${d.manaMax?`<div class="kv"><span class="k">Mana</span><span class="v">${d.manaMax}</span></div>`:""}
      <div class="kv"><span class="k">Wounds</span><span class="v">${d.woundsMax} max</span></div>
      <div class="divider"></div>
      <div class="panel-title" style="border:0;padding:0;margin-bottom:8px">Skills</div>
      ${N.SKILLS.map(sk=>`<div class="kv" style="padding:3px 0"><span class="k">${sk.name} <span class="t-${sk.stat.toLowerCase()}" style="font-size:.68rem">${sk.stat}</span></span><span class="v">${fmt(skillBonus(b,sk.key))}</span></div>`).join("")}
    </div>`;
}

function finalizeHero(){
  const b=S.builder;ensureDraft();
  if(!b.name.trim()){toast("Give your hero a name first.");b.step=6;saveDraft();render();return}
  const cl=cobj(b.class);
  const c={
    id:uid(),name:b.name.trim(),
    class:b.class,ancestry:b.ancestry,background:b.background,subclass:b.subclass||"",
    motivation:b.motivation||"",height:b.height||"",weight:b.weight||"",
    level:b.level||1,
    stats:{...b.stats},statArray:b.statArray,
    skills:{...b.skills},languages:[...(b.languages||[])],utilities:[...(b.utilities||[])],
    hpMax:hpMaxCalc({class:b.class,ancestry:b.ancestry,level:b.level,stats:b.stats}),
    hpCur:0,hdCur:hdMax(b),wounds:0,manaCur:0,
    inventory:(b.inventory||gearListFor(b)).map(it=>({...it})),
    gold:b.gold||0,notes:"",conditions:[],
    createdAt:Date.now(),updatedAt:Date.now()
  };
  c.hpCur=c.hpMax;
  c.manaCur=manaMax(c);
  S.chars.push(c);save();
  S.builder=null;saveDraft();
  S.id=c.id;S.ui.sheetTab="actions";
  toast("Hero forged!");go("sheet",{id:c.id});
}

/* =====================================================================
   LEVEL UP
   ===================================================================== */
V.levelup=function(v){
  const c=cur();if(!c){v.innerHTML='<div class="panel empty">No hero selected.</div>';return}
  const cl=cobj(c.class);const next=c.level+1;
  if(c.level>=20){v.innerHTML=`<div class="panel" style="text-align:center;padding:30px"><h2>${esc(c.name)} has reached Level 20</h2><p class="muted">${esc(cl.progression[20][0].split(".")[0])} — the journey is complete.</p></div>`;return}
  const feats=cl.progression[next]||[];
  const sub=c.subclass?cl.subclasses.find(s=>s.name===c.subclass):null;
  const subFeats=sub?(sub.features[next]||[]):[];
  v.innerHTML=`<div class="panel mbs" style="padding:18px 20px">
    <h1>Level Up — ${esc(c.name)}</h1>
    <p class="muted small" style="margin:0">Advancing Level ${c.level} &rarr; ${next}. The GM grants levels after appropriately challenging quests. Roll your Hit Die with advantage and add it to max HP.</p>
  </div>`;
  const wrap=el("div","build-grid");
  const main=el("div");const side=el("div","preview");
  wrap.append(main,side);v.appendChild(wrap);

  /* HP roll */
  const d=hdSize(c);
  if(S._hp==null){S._hp=null;rollHD(d).then(v=>{S._hp=v;if(S.route==="levelup")render();})}
  const hpBox=el("div","panel mbs");
  hpBox.innerHTML=`<div class="panel-title">1 &middot; Roll Hit Die (d${d}, advantage)</div>
    <div class="flex gap center" style="gap:14px">
      <div class="dice-stage" style="flex:0 0 auto;padding:14px 22px;margin:0;min-width:120px">
        <div class="d-total" style="font-size:2.2rem">${S._hp==null?'<span class="dice-rolling">rolling&hellip;</span>':"+"+S._hp}</div>
        <div class="d-expr">to max HP</div>
      </div>
      <div class="flex gap wrap">
        <button class="btn ghost sm" id="hpReroll">Reroll</button>
        <button class="btn ghost sm" id="hpAvg">Take Average (${Math.ceil((d+1)/2)})</button>
        <span class="small muted" style="flex-basis:100%">Max HP: ${c.hpMax} &rarr; <b class="t-gold">${S._hp==null?"&hellip;":c.hpMax+S._hp}</b></span>
      </div>
    </div>`;
  main.appendChild(hpBox);
  hpBox.querySelector("#hpReroll").onclick=()=>{S._hp=null;render();rollHD(d).then(v=>{S._hp=v;if(S.route==="levelup")render();})};
  hpBox.querySelector("#hpAvg").onclick=()=>{S._hp=Math.ceil((d+1)/2);render()};

  /* stat increases at this level (parse from feature text) */
  const asiKey=feats.some(f=>/Key Stat Increase/i.test(f));
  const asiSec=feats.some(f=>/Secondary Stat Increase/i.test(f));
  const statBox=el("div","panel mbs");
  statBox.innerHTML=`<div class="panel-title">2 &middot; ${asiKey||asiSec?"Stat Increases":"Class Features"} <span class="ph-r">level ${next}</span></div>
    ${asiKey?`<div class="field"><label>Key Stat Increase (+1 to ${cl.keyStats.join(" or ")})</label>
      <select id="asiK">${cl.keyStats.map(s=>`<option value="${s}">${s} (${fmt(stat(c,s))} &rarr; ${fmt(stat(c,s)+1)})</option>`).join("")}</select></div>`:""}
    ${asiSec?`<div class="field"><label>Secondary Stat Increase (+1 to ${secStatKeys(c).join(" or ")})</label>
      <select id="asiS">${secStatKeys(c).map(s=>`<option value="${s}">${s} (${fmt(stat(c,s))} &rarr; ${fmt(stat(c,s)+1)})</option>`).join("")}</select></div>`:""}
    ${asiKey||asiSec?"":'<div class="small muted">No stat increase at this level — see features below.</div>'}`;
  main.appendChild(statBox);

  /* skill point */
  const skBox=el("div","panel mbs");
  const spent=skillPointsSpent(c),total=skillPointsTotal(c)+1;/* this level grants +1 */
  skBox.innerHTML=`<div class="panel-title">3 &middot; Skill Point <span class="ph-r">+1 this level &middot; may move 1 between skills</span></div>
    <div class="sk-alloc">${N.SKILLS.map(sk=>{const alloc=skillAllocated(c,sk.key);const tot2=skillBonus(c,sk.key);
      return `<div class="skarow" style="--sc:var(--${sk.stat.toLowerCase()})"><span class="ska-bar"></span>
        <span class="ska-name">${sk.name}<small>${sk.stat}</small></span>
        <button class="ska-btn" data-sk="${sk.key}" data-d="-1" ${alloc<=0?"disabled":""}>&minus;</button>
        <span class="ska-pts">${alloc?fmt(alloc):"&middot;"}</span>
        <button class="ska-btn" data-sk="${sk.key}" data-d="1">+</button>
        <span class="ska-val">${fmt(tot2)}</span></div>`}).join("")}</div>`;
  main.appendChild(skBox);
  skBox.querySelectorAll("[data-sk]").forEach(bt=>bt.onclick=()=>{
    const k=bt.dataset.sk,dd=bt.dataset.d;
    if(dd==="1")c.skills[k]=(c.skills[k]||0)+1;
    else if((c.skills[k]||0)>0)c.skills[k]--;
    save();render()});

  /* features gained */
  const featBox=el("div","panel mbs");
  featBox.innerHTML=`<div class="panel-title">4 &middot; Features Gained at Level ${next} <span class="ph-r">${esc(cl.name)}</span></div>
    ${feats.map(f=>`<div class="feat"><div class="f-name">${esc(f.split(".")[0])}</div><div class="f-text">${esc(f)}</div></div>`).join("")}
    ${subFeats.map(f=>`<div class="feat red"><div class="f-name">${esc(f.split(".")[0])} <span class="lvl-t">${esc(c.subclass)}</span></div><div class="f-text">${esc(f)}</div></div>`).join("")}`;
  main.appendChild(featBox);

  /* subclass pick at 3/7/11/15 if missing */
  if([3,7,11,15].includes(next)&&!c.subclass){
    const subBox=el("div","panel mbs");
    subBox.innerHTML=`<div class="panel-title">Choose Your Subclass</div>
      <div class="opt-grid" style="grid-template-columns:1fr">${cl.subclasses.map(s=>`
        <button class="opt" data-sub="${esc(s.name)}"><div class="o-name" style="font-size:.95rem">${esc(s.name)}</div>
        <div class="o-sub">${esc(s.desc)}</div></button>`).join("")}</div>`;
    main.appendChild(subBox);
    subBox.querySelectorAll("[data-sub]").forEach(bt=>bt.onclick=()=>{
      c.subclass=bt.dataset.sub;save();render();toast("Subclass chosen: "+bt.dataset.sub)});
  }

  /* confirm */
  const conf=el("div","flex gap" );
  conf.style.justifyContent="flex-end";
  conf.innerHTML=`<button class="btn ghost" id="luCancel">Cancel</button>
    <button class="btn red" id="luOk">Confirm Level ${next} &rarr;</button>`;
  main.appendChild(conf);
  conf.querySelector("#luCancel").onclick=()=>{S._hp=null;go("sheet",{id:c.id})};
  conf.querySelector("#luOk").onclick=()=>{
    const gain=S._hp||Math.ceil((d+1)/2);
    c.level=next;
    c.hpMax=(c.hpMax||derive(c).hpMax)+gain;c.hpCur=c.hpMax;
    c.hdCur=hdMax(c);
    c.manaCur=manaMax(c);
    const ak=$("#asiK");if(ak)c.stats[ak.value]=(c.stats[ak.value]||0)+1;
    const as2=$("#asiS");if(as2)c.stats[as2.value]=(c.stats[as2.value]||0)+1;
    c.updatedAt=Date.now();save();
    S._hp=null;
    toast(`Level ${next}! +${gain} max HP.`);
    go("sheet",{id:c.id});
  };

  /* side: milestone table */
  let rows="";
  for(let l=1;l<=20;l++){
    const fs=cl.progression[l]||[];
    const past=l<=next;
    rows+=`<tr style="${l===next?"outline:1px solid var(--red-dk)":""}"><td style="color:${l===next?"var(--red2)":past?"var(--brass2)":"var(--tx4)"};font-weight:700">${l}</td>
      <td style="${past?"":"opacity:.5"}">${esc(fs.map(f=>f.split(".")[0]).join(" &middot; "))}</td></tr>`;
  }
  side.innerHTML=`<div class="panel">
    <div class="panel-title">${esc(cl.name)} Progression <span class="ph-r">next: ${next}</span></div>
    <div class="tblwrap"><table class="ref"><thead><tr><th>Lvl</th><th>Features</th></tr></thead><tbody>${rows}</tbody></table></div>
  </div>`;
};

/* =====================================================================
   COMPENDIUM
   ===================================================================== */
const COMP_CATS=[["classes","Classes"],["spells","Spells"],["equipment","Equipment"],["magic","Magic Items"],["utility","Utility Spells"],["conditions","Conditions"],["boons","Boons"],["rules","Quick Rules"]];
V.compendium=function(v){
  const cat=S.comp.cat||"classes";
  v.innerHTML=`<div class="panel mbs" style="padding:16px 18px">
    <h1>Compendium</h1>
    <p class="muted small" style="margin:0">${allClasses().length} classes &middot; ${N.SPELLS.length} spells &middot; ${N.UTILITY_SPELLS.length} utility spells &middot; ${N.ARMOR.length+N.WEAPONS_MELEE.length+N.WEAPONS_RANGED.length+N.GEAR.length} equipment entries &middot; ${N.MAGIC_ITEMS.length} magic items &middot; ${N.CONDITIONS.length} conditions &middot; ${N.BOONS_MINOR.length+N.BOONS_MAJOR.length+N.BOONS_EPIC.length} boons</p>
  </div>`;
  const tb=el("div","tabbar mb");
  COMP_CATS.forEach(([k,l])=>{const t=el("div","tab"+(cat===k?" on":""));t.textContent=l;
    t.onclick=()=>{S.comp.cat=k;S.comp.q="";S.comp.school=null;S.comp.rarity=null;render()};tb.appendChild(t)});
  v.appendChild(tb);
  const body=el("div");v.appendChild(body);
  switch(cat){
    case"classes":compClasses(body);break;
    case"spells":compSpells(body);break;
    case"equipment":compEquip(body);break;
    case"magic":compMagic(body);break;
    case"utility":compUtility(body);break;
    case"conditions":compConds(body);break;
    case"boons":compBoons(body);break;
    case"rules":compRules(body);break;
  }
};
function compSearch(v,placeholder){
  const s=el("div","comp-search mbs");
  s.innerHTML=`${ICONS.search}<input class="input" id="compQ" placeholder="${placeholder}" value="${esc(S.comp.q||"")}">`;
  v.appendChild(s);
  s.querySelector("#compQ").oninput=e=>{S.comp.q=e.target.value;rerenderComp()};
}
let _compBody=null;
function rerenderComp(){if(_compBody){_compBody.innerHTML="";compBodyInto(_compBody)}}
function compBodyInto(v){const cat=S.comp.cat||"classes";
  if(cat==="classes")compClassesList(v);
  else if(cat==="spells")compSpellsList(v);
  else if(cat==="equipment")compEquipList(v);
  else if(cat==="magic")compMagicList(v);
  else if(cat==="conditions")compCondsList(v);
}
function resCard(html){const r=el("div","res");r.innerHTML=html;return r}

function compClasses(v){
  compSearch(v,"Search classes…");
  _compBody=el("div");v.appendChild(_compBody);compClassesList(_compBody);
}
function compClassesList(v){
  const q=(S.comp.q||"").toLowerCase();
  const grid=el("div","result-grid");v.appendChild(grid);
  allClasses().filter(c=>!q||c.name.toLowerCase().includes(q)||c.tagline.toLowerCase().includes(q)).forEach(ck=>{
    const c=CL[ck.key];
    const card=resCard(`
      <div class="r-top"><span class="r-name">${ICONS[c.icon]||""} ${esc(c.name)}</span>
        <span class="badge brass">${"&#9670;".repeat(c.complexity)}<span style="opacity:.35">${"&#9670;".repeat(3-c.complexity)}</span></span></div>
      <div class="r-tags"><span class="badge">KEY ${c.keyStats.join("/")}</span><span class="badge">d${c.hitDie} HD</span>
        <span class="badge">HP ${c.startHP}</span><span class="badge red">${c.saves.adv}+ / ${c.saves.dis}&minus;</span></div>
      <div class="r-text">${esc(c.tagline)}</div>
      <div class="r-text small muted">Armor: ${esc(c.armor)} &middot; Weapons: ${esc(c.weapons)} &middot; Gear: ${esc(c.startGear.join(", "))}</div>`);
    card.onclick=()=>classModal(ck.key);
    grid.appendChild(card);
  });
}
function classModal(key){
  const c=CL[key];
  let rows="";for(let l=1;l<=20;l++){const fs=c.progression[l]||[];
    rows+=`<tr><td style="color:var(--brass2);font-weight:700">${l}</td><td>${fs.map(f=>`<div style="margin-bottom:3px">${esc(f)}</div>`).join("")}</td></tr>`}
  const lists={};c.abilities.forEach(a=>{(lists[a.list]=lists[a.list]||[]).push(a)});
  modal(`<h3>${ICONS[c.icon]||""} ${esc(c.name)}</h3>
    <div class="small muted" style="margin-bottom:8px">${esc(c.intro)}</div>
    <div class="r-tags" style="display:flex;gap:5px;flex-wrap:wrap;margin-bottom:10px">
      <span class="badge">KEY ${c.keyStats.join("/")}</span><span class="badge">d${c.hitDie} HD &middot; HP ${c.startHP}</span>
      <span class="badge red">Saves ${c.saves.adv}+ / ${c.saves.dis}&minus;</span><span class="badge">${esc(c.armor)}</span><span class="badge">${esc(c.weapons)}</span></div>
    ${c.resource?`<div class="feat red"><div class="f-name">${esc(c.resource.name)}</div><div class="f-text">${esc(c.resource.desc)}</div></div>`:""}
    <div class="panel-title" style="margin-top:12px">Subclasses</div>
    ${c.subclasses.map(s=>`<div class="feat"><div class="f-name">${esc(s.name)}${s.story?' <span class="badge red">story</span>':""}</div><div class="f-text">${esc(s.desc)}</div></div>`).join("")}
    ${Object.entries(lists).map(([ls,arr])=>`<div class="panel-title" style="margin-top:12px">${esc(ls)} (${arr.length})</div>
      ${arr.map(a=>`<div class="feat"><div class="f-name">${esc(a.name)}</div><div class="f-text">${esc(a.text)}</div></div>`).join("")}`).join("")}
    <div class="panel-title" style="margin-top:12px">Level Progression</div>
    <div class="tblwrap"><table class="ref"><thead><tr><th style="width:36px">Lvl</th><th>Features</th></tr></thead><tbody>${rows}</tbody></table></div>
    <div class="small muted mt">${esc(c.retrain)}</div>
    <div class="flex gap mt"><button class="btn brass sm" id="cmBuild">Build a ${esc(c.name)}</button>
      <button class="btn ghost sm" onclick="document.getElementById('modalBg').classList.remove('on')">Close</button></div>`);
  $("#cmBuild").onclick=()=>{closeModal();ensureDraft();S.builder.class=key;if(!S.builder.statsManual)autoStats(S.builder);S.builder.step=1;saveDraft();go("builder")};
}

function compSpells(v){
  compSearch(v,"Search spells by name, school, tier…");
  const flt=el("div","flex gap wrap mbs");
  flt.innerHTML=`<span class="chip ${!S.comp.school?"on":""}" data-s="">All Schools</span>`+
    N.SCHOOLS.filter(s=>s.key!=="Utility").map(s=>`<span class="chip ${S.comp.school===s.key?"on":""}" data-s="${s.key}"><span class="dot" style="background:${s.color}"></span>${s.key}</span>`).join("");
  v.appendChild(flt);
  flt.querySelectorAll("[data-s]").forEach(ch=>ch.onclick=()=>{S.comp.school=ch.dataset.s||null;render()});
  _compBody=el("div");v.appendChild(_compBody);compSpellsList(_compBody);
}
function compSpellsList(v){
  const q=(S.comp.q||"").toLowerCase();
  const list=N.SPELLS.filter(s=>(!S.comp.school||s.school===S.comp.school)&&
    (!q||s.name.toLowerCase().includes(q)||s.school.toLowerCase().includes(q)||String(s.tier).toLowerCase().includes(q)))
    .sort((a,b)=>a.school===b.school?tierSort(a.tier)-tierSort(b.tier):a.school.localeCompare(b.school));
  const grid=el("div","result-grid");v.appendChild(grid);
  list.forEach(sp=>{
    grid.appendChild(resCard(`
      <div class="r-top"><span class="r-name" style="color:${schoolColor(sp.school)}">${esc(sp.name)}</span>
        <span class="badge">${tierLabel(sp.tier)}</span></div>
      <div class="r-tags">${schoolBadge(sp.school)}
        <span class="badge">${sp.actions} action${sp.actions==="1"?"":"s"}</span>
        ${sp.range&&sp.range!=="—"?`<span class="badge">${esc(sp.range)}</span>`:""}
        ${sp.target?`<span class="badge">${esc(sp.target)}</span>`:""}
        ${sp.damage&&sp.damage!=="—"?`<span class="badge brass">${esc(sp.damage)}</span>`:""}</div>
      <div class="r-text">${sp.text}${sp.upcast?` <span class="hl">Upcast: ${esc(sp.upcast)}</span>`:""}</div>`));
  });
  if(!list.length)grid.appendChild(el("div","empty","No spells match."));
}

function compEquip(v){
  compSearch(v,"Search weapons, armor, gear…");
  _compBody=el("div");v.appendChild(_compBody);compEquipList(v);
}
function compEquipList(v){
  const q=(S.comp.q||"").toLowerCase();
  const groups=[
    ["Melee Weapons",N.WEAPONS_MELEE],["Ranged Weapons",N.WEAPONS_RANGED],
    ["Armor",N.ARMOR.filter(a=>a.cat!=="Shield")],["Shields",N.ARMOR.filter(a=>a.cat==="Shield")],
    ["Adventuring Gear",N.GEAR]];
  groups.forEach(([title,arr])=>{
    const items=arr.filter(x=>!q||x.name.toLowerCase().includes(q));
    if(!items.length)return;
    const sec=el("div","panel mbs");
    sec.innerHTML=`<div class="panel-title">${title} <span class="ph-r">${items.length} entries</span></div>
      <div class="tblwrap"><table class="ref"><thead><tr><th>Name</th><th>Damage / Armor</th><th class="hide-sm">Properties</th><th class="num">Cost</th><th class="num">Slots</th></tr></thead>
      <tbody>${items.map(x=>`<tr><td>${esc(x.name)}</td>
        <td>${x.damage?`<span class="t-gold">${esc(x.damage)}</span> <span class="muted small">${esc(x.type||"")}</span>`:x.armor?`<span class="t-gold">${esc(x.armor)}</span>`:`<span class="muted small">${esc(x.props||"")}</span>`}</td>
        <td class="hide-sm muted small">${esc(x.props?(Array.isArray(x.props)?x.props.join(", "):x.props):x.req?"Req "+x.req:"")}</td>
        <td class="num">${typeof x.cost==="number"?gp(x.cost):esc(x.cost||"—")}</td>
        <td class="num">${x.slots||1}</td></tr>`).join("")}</tbody></table></div>`;
    v.appendChild(sec);
  });
  const ref=el("div","panel");
  ref.innerHTML=`<div class="panel-title">Weapon Properties</div>
    ${N.WEAPON_PROPS.map(p=>`<div class="kv"><span class="k">${esc(p.name)}</span><span class="v small" style="max-width:70%">${esc(p.text)}</span></div>`).join("")}`;
  v.appendChild(ref);
}

function compMagic(v){
  compSearch(v,"Search magic items…");
  const flt=el("div","flex gap wrap mbs");
  flt.innerHTML=`<span class="chip ${!S.comp.rarity?"on":""}" data-r="">All Rarities</span>`+
    N.RARITY.map(r=>`<span class="chip ${S.comp.rarity===r.name?"on":""}" data-r="${r.name}"><span class="dot" style="background:${r.color}"></span>${r.name}</span>`).join("");
  v.appendChild(flt);
  flt.querySelectorAll("[data-r]").forEach(ch=>ch.onclick=()=>{S.comp.rarity=ch.dataset.r||null;render()});
  _compBody=el("div");v.appendChild(_compBody);compMagicList(v);
}
function compMagicList(v){
  const q=(S.comp.q||"").toLowerCase();
  const list=N.MAGIC_ITEMS.filter(it=>(!S.comp.rarity||it.rarity===S.comp.rarity)&&(!q||it.name.toLowerCase().includes(q)||it.rarity.toLowerCase().includes(q)));
  const grid=el("div","result-grid");v.appendChild(grid);
  list.forEach(it=>{grid.appendChild(resCard(`
    <div class="r-top"><span class="r-name">${esc(it.name)}</span>${rarityBadge(it.rarity)}</div>
    <div class="r-tags"><span class="badge">${esc(it.type)}</span></div>
    <div class="r-text">${esc(it.text)}</div>`))});
  const tbl=el("div","panel mt");
  tbl.innerHTML=`<div class="panel-title">Rarity Guide</div>
    <div class="tblwrap"><table class="ref"><thead><tr><th>Rarity</th><th>Typically Found</th><th>Cost</th></tr></thead>
    <tbody>${N.RARITY.map(r=>`<tr><td style="color:${r.color};font-weight:600">${r.name}</td><td>${r.found}</td><td>${r.cost}</td></tr>`).join("")}</tbody></table></div>`;
  v.appendChild(tbl);
}

function compUtility(v){
  compSearch(v,"Search utility spells…");
  const q=(S.comp.q||"").toLowerCase();
  const grid=el("div","result-grid");
  N.UTILITY_SPELLS.filter(u=>!q||u.name.toLowerCase().includes(q)||u.school.toLowerCase().includes(q)).forEach(u=>{
    grid.appendChild(resCard(`
      <div class="r-top"><span class="r-name" style="color:${schoolColor(u.school)}">${esc(u.name)}</span>${schoolBadge(u.school)}</div>
      <div class="r-text">${esc(u.text)}</div>`));
  });
  v.appendChild(grid);
}

function compConds(v){
  compSearch(v,"Search conditions…");
  const q=(S.comp.q||"").toLowerCase();
  const grid=el("div","result-grid");
  N.CONDITIONS.filter(c2=>!q||c2.name.toLowerCase().includes(q)||c2.text.toLowerCase().includes(q)).forEach(c2=>{
    grid.appendChild(resCard(`<div class="r-top"><span class="r-name">${esc(c2.name)}</span></div><div class="r-text">${esc(c2.text)}</div>`));
  });
  v.appendChild(grid);
}
function compCondsList(v){compConds(v)}

function compBoons(v){
  const mk=(title,arr)=>{const sec=el("div","panel mbs");
    sec.innerHTML=`<div class="panel-title">${title} <span class="ph-r">${arr.length} boons</span></div>`+
      arr.map(b=>`<div class="feat"><div class="f-name">${esc(b.name)}</div><div class="f-text">${esc(b.text)}</div></div>`).join("");
    v.appendChild(sec)};
  mk("Epic Boons — chosen at level 19",N.BOONS_EPIC);
  mk("Major Boons — may replace a stat increase",N.BOONS_MAJOR);
  mk("Minor Boons",N.BOONS_MINOR);
  const note=el("div","panel");
  note.innerHTML=`<div class="panel-title">Lodging Boons</div>
    <div class="small" style="color:var(--tx2)">Lavish lodging (10 gp/day) grants a 1d8 Temporary Boon until your next Safe Rest: 1 Recover 2 extra Wounds &middot; 2 Gain LVL temp HP &middot; 3 Gain KEY temp Hit Dice &middot; 4 +1 Speed &middot; 5 Inspired (reroll any die once) &middot; 6 Advantage vs Fear/Charm &middot; 7 Learn an important rumor &middot; 8 +KEY mana.</div>`;
  v.appendChild(note);
}

function compRules(v){
  v.innerHTML=`
  <div class="result-grid" style="grid-template-columns:1fr">
    <div class="panel mbs"><div class="panel-title">Stats &amp; KEY</div>
      <div class="small" style="color:var(--tx2)">4 stats (2 Key, 2 Secondary), max typically +5. <b class="t-gold">KEY</b> = use one of your class's Key Stats. A stat before a die = number of dice: <b>WIL d8</b> with WIL +2 &rarr; <b>2d8</b>.</div>
      <div class="mt">${N.STATS.map(s=>`<div class="kv"><span class="k t-${s.color.toLowerCase()}">${s.key} — ${s.name}</span><span class="v small" style="max-width:72%">${esc(s.desc)}</span></div>`).join("")}</div></div>
    <div class="panel mbs"><div class="panel-title">Checks &amp; Saves</div>
      <div class="small" style="color:var(--tx2)">Roll 1d20 + bonus (skill max +12). Meet or exceed the DC. Nat 1 fails, nat 20 succeeds. Saves: 1 advantaged, 1 disadvantaged, 2 neutral. DC for effects you cause = <b class="t-gold">10+KEY</b>.</div>
      <div class="tblwrap mt"><table class="ref"><thead><tr><th>Difficulty</th><th class="num">DC</th><th>Example</th></tr></thead>
      <tbody>${N.DCS.map(d=>`<tr><td>${d.name}</td><td class="num" style="color:var(--brass2)">${d.val}</td><td class="muted small">${esc(d.ex)}</td></tr>`).join("")}</tbody></table></div></div>
    <div class="panel mbs"><div class="panel-title">Combat</div>
      ${N.HEROIC_ACTIONS.map(a=>`<div class="feat"><div class="f-name">${a.name}</div><div class="f-text">${a.text}</div></div>`).join("")}
      <div class="panel-title" style="margin-top:10px">Reactions</div>
      ${N.REACTIONS.map(r=>`<div class="feat red"><div class="f-name">${r.name}</div><div class="f-text">${r.text}</div></div>`).join("")}
      <div class="feat"><div class="f-name">Monster Armor</div><div class="f-text">${N.MONSTER_RULES.armor}</div></div></div>
    <div class="panel mbs"><div class="panel-title">HP, Wounds &amp; Dying</div>
      <div class="kv"><span class="k">At 0 HP</span><span class="v small">Dying: 1 Wound, actions limited to 1, Concentration broken.</span></div>
      <div class="kv"><span class="k">Damage while Dying</span><span class="v small">2 Wounds (crit: 3).</span></div>
      <div class="kv"><span class="k">Attack/cast while Dying</span><span class="v small">1 Wound unless DC 10 STR save.</span></div>
      <div class="kv"><span class="k">Death</span><span class="v small">6 Wounds (default; modified by ancestry/background).</span></div>
      <div class="kv"><span class="k">Hit Dice</span><span class="v small">Max 1 at L1, +1/level; recover all on Safe Rest.</span></div></div>
    <div class="panel mbs"><div class="panel-title">Resting &amp; Downtime</div>
      ${N.RESTS.map(r=>`<div class="feat"><div class="f-name">${r.name} <span class="lvl-t">${r.time}</span></div><div class="f-text">${r.text}</div></div>`).join("")}
      <div class="flex gap wrap mt">${N.DOWNTIME.map(d=>`<span class="badge">${d}</span>`).join("")}</div></div>
    <div class="panel mbs"><div class="panel-title">Inventory</div>
      <div class="kv"><span class="k">Slots</span><span class="v">10 + STR</span></div>
      <div class="kv"><span class="k">1 slot</span><span class="v small">1-handed weapon, shield, worn armor, stack of javelins, 500 gp, or 2 potions.</span></div>
      <div class="kv"><span class="k">2 slots</span><span class="v small">2-handed weapon, unworn armor, bulky items.</span></div>
      <div class="kv"><span class="k">Grouping</span><span class="v small">Small related items can share a slot (e.g. Camping Supplies).</span></div></div>
    <div class="panel mbs"><div class="panel-title">Spells &amp; Mana</div>
      <div class="kv"><span class="k">Mana cost</span><span class="v">= spell tier; cantrips free</span></div>
      <div class="kv"><span class="k">Casting</span><span class="v small">1 hand free (or focus) + speech; upcast to unlocked tier.</span></div>
      <div class="kv"><span class="k">AoE / multi-target</span><span class="v small">Never miss or crit; one roll applies to all.</span></div>
      <div class="kv"><span class="k">Scrolls</span><span class="v small">No mana needed; DC 10 Arcana if you don't know the school. Tier N ≈ ${gp(N.SCROLL_COSTS[3])} at tier 3.</span></div>
      <div class="kv"><span class="k">Wands</span><span class="v small">DC 10+tier Arcana if not proficient; rechargeable.</span></div></div>
    <div class="panel"><div class="panel-title">Sizes</div>
      ${N.SIZES.map(s=>`<div class="kv"><span class="k">${s.name}</span><span class="v small">${esc(s.text)}</span></div>`).join("")}</div>
  </div>`;
}

/* =====================================================================
   DICE ROLLER
   ===================================================================== */
V.dice=function(v){
  const c=S.id?cur():null;
  if(window.Dice3D)window.Dice3D.prewarm();
  v.innerHTML=`<div class="panel mbs" style="padding:16px 18px">
    <h1>Dice Roller</h1>
    <p class="muted small" style="margin:0">Nimble rules: the <b>Primary Die</b> (leftmost) decides hit/miss — nat 1 misses, its max <b>explodes</b> (roll again &amp; add, repeat). Crits ignore monster armor. KEY = your highest Key Stat.</p>
  </div>`;
  const wrap=el("div","build-grid");
  const main=el("div");const side=el("div","preview");
  wrap.append(main,side);v.appendChild(wrap);

  main.innerHTML=`
    <div class="dice-stage" id="stage">
      <div class="d-total" id="dTotal">&mdash;</div>
      <div class="d-expr" id="dExpr">pick a die or enter an expression</div>
      <div class="d-dice" id="dDice"></div>
    </div>
    <div class="panel mbs"><div class="panel-title">Quick Dice</div>
      <div class="dice-btns">${[4,6,8,10,12,20,100].map(s=>`<button class="diebtn" data-die="${s}">d${s}</button>`).join("")}</div></div>
    <div class="panel mbs"><div class="panel-title">Expression / Attack</div>
      <div class="flex gap mbs"><input class="input" id="expr" placeholder="2d6+STR &middot; 1d12+KEY &middot; 4d4+DEX"><button class="btn red" id="exprGo">Roll</button></div>
      <div class="flex gap wrap">
        <span class="chip ${S.dice.adv?"on":""}" id="cAdv">Advantage</span>
        <span class="chip ${S.dice.dis?"on":""}" id="cDis">Disadvantage</span>
        <span class="chip ${S.dice.vicious?"on":""}" id="cVic">Vicious</span>
      </div>
      ${c?`<div class="divider"></div>
      <div class="flex gap wrap">
        <button class="btn ghost sm" id="rInit">Initiative</button>
        <button class="btn ghost sm" id="rAtk">Weapon Attack</button>
        <button class="btn ghost sm" id="rSkill">Skill Check</button>
        <button class="btn ghost sm" id="rSave">Save</button>
      </div>`:""}
    </div>`;
  function rolling(label){$("#dTotal").className="d-total";$("#dTotal").innerHTML='<span class="dice-rolling">rolling&hellip;</span>';$("#dExpr").textContent=label||"";$("#dDice").innerHTML="";}
  /* quick dice */
  main.querySelectorAll("[data-die]").forEach(b=>b.onclick=async()=>{
    const s=+b.dataset.die;
    rolling("1d"+s);
    const r=await rollExpr("1d"+s,c||{stats:{}},{adv:S.dice.adv,dis:S.dice.dis});
    showStage("1d"+s,r)});
  const go2=async()=>{const ex=$("#expr").value.trim();if(!ex)return;
    rolling(ex);
    const r=await rollExpr(ex,c||{stats:{}},{adv:S.dice.adv,dis:S.dice.dis,vicious:S.dice.vicious});
    if(!r){toast("Couldn't parse expression.");return}
    showStage(ex,r);addHist(ex,r)};
  main.querySelector("#exprGo").onclick=go2;
  $("#expr").addEventListener("keydown",e=>{if(e.key==="Enter")go2()});
  main.querySelector("#cAdv").onclick=()=>{S.dice.adv=S.dice.adv?0:1;S.dice.dis=0;render()};
  main.querySelector("#cDis").onclick=()=>{S.dice.dis=S.dice.dis?0:1;S.dice.adv=0;render()};
  main.querySelector("#cVic").onclick=()=>{S.dice.vicious=!S.dice.vicious;render()};
  if(c){
    main.querySelector("#rInit").onclick=async()=>{rolling("Initiative");const r=await rollD20(initiative(c),{});showCheck("Initiative",r)};
    main.querySelector("#rAtk").onclick=async()=>{
      const w=(c.inventory||[]).find(it=>it.cat==="Weapon"&&it.damage);
      if(w){rolling(w.damage);const r=await rollExpr(w.damage,c,{vicious:(w.props||[]).includes("Vicious")});showStage(w.damage,r);addHist(w.damage,r)}
      else{rolling("1d4+STR (unarmed)");const r=await rollExpr("1d4+STR",c,{});showStage("1d4+STR (unarmed)",r)}};
    main.querySelector("#rSkill").onclick=()=>skillModal(c);
    main.querySelector("#rSave").onclick=()=>saveModal(c);
  }
  /* history */
  side.innerHTML=`<div class="panel">
    <div class="panel-title">Roll History <span class="ph-r"><span id="clrH" style="cursor:pointer;text-decoration:underline">clear</span></span></div>
    <div class="roll-log" id="hist">${S.dice.hist.map(h=>`<div class="rl">${h}</div>`).join("")||'<div class="muted small">No rolls yet.</div>'}</div>
  </div>`;
  side.querySelector("#clrH").onclick=()=>{S.dice.hist=[];render()};

  function showStage(ex,r){
    $("#dTotal").className="d-total "+(r.miss?"miss":r.crit?"crit":"");
    $("#dTotal").textContent=r.total;
    $("#dExpr").textContent=ex+(r.mod?(r.mod>0?"  +"+r.mod+" mod":"  "+r.mod+" mod"):"");
    $("#dDice").innerHTML=r.dice.map(d=>`<span class="die ${d.primary?"primary":""} ${d.exploded?"exploded":""}">${d.v}${d.primary?"<span class='lbl'>primary</span>":d.exploded?"<span class='lbl'>crit!</span>":""}</span>`).join("");
  }
  function showCheck(label,r){
    $("#dTotal").className="d-total "+(r.fumble?"miss":r.crit?"crit":"");
    $("#dTotal").textContent=r.total;
    $("#dExpr").textContent=label+" · d20 + bonus";
    $("#dDice").innerHTML=`<span class="die primary">${r.nat}<span class="lbl">d20</span></span>`;
    addHist2(`${label}: nat ${r.nat} &rarr; <b>${r.total}</b>${r.crit?' <span class="crit">CRIT</span>':r.fumble?' <span class="miss">fumble</span>':""}`);
  }
  function addHist(ex,r){S.dice.hist.unshift(`${esc(ex)} &rarr; <b>${r.total}</b>${r.crit?' <span class="crit">CRIT</span>':r.miss?' <span class="miss">MISS</span>':""} <span style="color:var(--tx4)">(${r.dice.map(d=>d.v).join(", ")})</span>`);trimHist()}
  function addHist2(h){S.dice.hist.unshift(h);trimHist()}
  function trimHist(){if(S.dice.hist.length>40)S.dice.hist.length=40;
    const hh=$("#hist");if(hh)hh.innerHTML=S.dice.hist.map(h=>`<div class="rl">${h}</div>`).join("")}
};
function skillModal(c){
  modal(`<h3>Skill Check</h3><div class="flex gap wrap" style="flex-direction:column;gap:6px">
    ${N.SKILLS.map(s=>`<button class="btn ghost sm" data-skm="${s.key}" style="justify-content:flex-start">${s.name} <span class="muted">(${s.stat} ${fmt(skillBonus(c,s.key))})</span></button>`).join("")}</div>`);
  $$("#modal [data-skm]").forEach(b=>b.onclick=async()=>{const s=N.SKILLS.find(x=>x.key===b.dataset.skm);closeModal();
    const r=await rollD20(skillBonus(c,s.key),{});
    modal(`<h3>${esc(s.name)} Check</h3><div class="dice-stage" style="margin-bottom:10px">
      <div class="d-total ${r.fumble?"miss":r.crit?"crit":""}">${r.total}</div>
      <div class="d-expr">${s.stat} + points</div>
      <div class="d-dice"><span class="die primary">${r.nat}</span><span class="die">+${skillBonus(c,s.key)}</span></div></div>
      <div class="small muted">${r.fumble?"<b class='t-red'>Fumble (nat 1).</b>":r.crit?"<b class='t-gold'>Nat 20 — automatic success!</b>":"vs the DC."}</div>
      <div class="flex gap mt"><button class="btn ghost sm" onclick="document.getElementById('modalBg').classList.remove('on')">Close</button></div>`)});
}
function saveModal(c){
  const sv=savesMap(c);
  modal(`<h3>Saving Throw</h3><div class="flex gap wrap" style="flex-direction:column;gap:6px">
    ${N.STATS.map(s=>{const m=sv[s.key];return `<button class="btn ghost sm" data-svm="${s.key}" style="justify-content:flex-start">${s.key} Save <span class="muted">(${fmt(stat(c,s.key))}${m==="adv"?" · advantage":m==="dis"?" · disadvantage":""})</span></button>`}).join("")}</div>`);
  $$("#modal [data-svm]").forEach(b=>b.onclick=async()=>{const k=b.dataset.svm;closeModal();
    const opts={};const m=savesMap(c)[k];if(m==="adv")opts.adv=1;if(m==="dis")opts.dis=1;
    const r=await rollD20(stat(c,k),opts);
    modal(`<h3>${k} Save</h3><div class="dice-stage" style="margin-bottom:10px">
      <div class="d-total ${r.fumble?"miss":r.crit?"crit":""}">${r.total}</div>
      <div class="d-expr">d20 + ${k}${opts.adv?" (advantage)":opts.dis?" (disadvantage)":""}</div>
      <div class="d-dice"><span class="die primary">${r.nat}</span><span class="die">+${stat(c,k)}</span></div></div>
      <div class="small muted">${r.fumble?"<b class='t-red'>Fumble — nat 1 always fails.</b>":r.crit?"<b class='t-gold'>Nat 20 always saves!</b>":""}</div>
      <div class="flex gap mt"><button class="btn ghost sm" onclick="document.getElementById('modalBg').classList.remove('on')">Close</button></div>`)});
}

/* =====================================================================
   DASHBOARD
   ===================================================================== */
V.dashboard=function(v){
  const banner=el("div","hero-banner");
  banner.innerHTML=`
    <div class="tag">“Here there be heroes… where dragons soar and shadows gather.”</div>
    <h1>Nimble Companion</h1>
    <p>The complete digital toolkit for the <b>Nimble 2</b> tabletop RPG — a D&amp;D Beyond-grade character builder, live character sheet, smart inventory, and full level progression, built around Nimble's four-stat, three-action, exploding-crit engine. Installable and fully offline. <b>Free to use</b> — if you enjoy Nimble, please support it at <a href="https://nimbleRPG.com" target="_blank" rel="noopener" style="color:var(--brass2);text-decoration:underline">nimbleRPG.com</a>.</p>
    <div class="flex gap wrap" style="margin-top:10px">
      <button class="btn red" id="goBuild">${ICONS.plus} Create a Hero</button>
      <button class="btn ghost" id="goDice2">${ICONS.dice} Dice Roller</button>
      <button class="btn ghost" id="goComp2">Compendium</button>
    </div>`;
  v.appendChild(banner);
  banner.querySelector("#goBuild").onclick=()=>{ensureDraft();go("builder")};
  banner.querySelector("#goDice2").onclick=()=>go("dice");
  banner.querySelector("#goComp2").onclick=()=>go("compendium",{tab:"classes"});

  const sec=el("div","flex between center mbs");
  sec.innerHTML=`<h2 style="margin:0">Your Heroes</h2><button class="btn brass sm" id="newHero">${ICONS.plus} New Hero</button>`;
  v.appendChild(sec);
  sec.querySelector("#newHero").onclick=()=>{ensureDraft();go("builder")};

  if(!S.chars.length){
    const e=el("div","panel empty");
    e.innerHTML=`${ICONS.empty}<div>No heroes yet — forge your first legend.</div>
      <button class="btn red" style="margin-top:10px" id="emptyBuild">Create a Hero</button>`;
    v.appendChild(e);e.querySelector("#emptyBuild").onclick=()=>{ensureDraft();go("builder")};
    return;
  }
  const grid=el("div","char-grid");v.appendChild(grid);
  S.chars.forEach(c=>{
    const d=derive(c);const cl=cobj(c.class);const a=aobj(c.ancestry);
    const card=el("div","char-card");
    card.innerHTML=`
      <span class="lvl-tag">LVL ${c.level}</span>
      <div class="cc-top">
        <div class="cc-portrait">${esc((c.name||"?")[0].toUpperCase())}</div>
        <div style="min-width:0">
          <div class="cc-name">${esc(c.name)}</div>
          <div class="cc-sub">${esc(cl.name)}${c.subclass?" · "+esc(c.subclass.split("—")[0].trim()):""}</div>
          <div class="cc-sub">${a?esc(a.name):""}</div>
        </div>
      </div>
      <div class="cc-stats">
        <span class="badge red">HP ${c.hpCur}/${d.hpMax}</span>
        <span class="badge">HD ${c.hdCur}/${d.hdMax}</span>
        ${d.manaMax?`<span class="badge brass">Mana ${c.manaCur}/${d.manaMax}</span>`:""}
        <span class="badge">Wounds ${c.wounds}/${d.woundsMax}</span>
        <span class="badge">Armor ${d.armor.val}</span>
      </div>
      <div class="hp-bar" style="height:7px"><i style="width:${Math.max(0,Math.round(c.hpCur/d.hpMax*100))}%"></i></div>`;
    card.onclick=()=>{S.id=c.id;S.ui.sheetTab="actions";go("sheet",{id:c.id})};
    grid.appendChild(card);
  });
};

/* =====================================================================
   ABOUT
   ===================================================================== */
V.about=function(v){
  v.innerHTML=`<div class="compat-about">
    <img src="nimble-compat-wide.png" alt="Powered by Nimble compatibility logo" class="compat-wide" width="360" height="194">
    <p class="disclaimer">This app is free to use for anyone who already owns the content, is trying the system out, or cannot afford to buy it right now. If you enjoy Nimble and are able, please support the game by purchasing the official content at <a href="https://nimbleRPG.com" target="_blank" rel="noopener">nimbleRPG.com</a>.</p>
    <p class="attribution">Nimble Companion is an independent product published under the Nimble 3rd Party Creator License. Nimble &copy; Nimble Co.</p>
  </div>
  <div class="panel" style="max-width:760px">
    <h1>About &amp; Data</h1>
    <p class="small muted">${N.META.license}</p>
    <p class="small muted">Sources: ${N.META.sources.join(" · ")}</p>
    <div class="divider"></div>
    <h3>3D Dice</h3>
    <p class="small" style="color:var(--tx2)">Every roll animates as real 3D dice tumbling across the screen (powered by <a href="https://github.com/3d-dice/dice-box" target="_blank" rel="noopener" style="color:var(--brass2)">@3d-dice/dice-box</a>, MIT). The dice values feed straight back into the sheet, so the 3D roll <i>is</i> the result. If your device can't render them, rolls fall back to instant 2D dice automatically.</p>
    <div class="flex gap wrap" style="align-items:center">
      <label class="switch-row"><input type="checkbox" id="dice3dToggle" ${window.Dice3D&&window.Dice3D.enabled?"checked":""}><span>3D dice overlay</span></label>
      <button class="btn ghost sm" id="dice3dTest">Test roll (2d6)</button>
    </div>
    <div class="divider"></div>
    <h3>Your data</h3>
    <p class="small" style="color:var(--tx2)">All heroes live in this browser's local storage — nothing is sent anywhere. Export heroes as JSON to back them up or move devices.</p>
    <div class="flex gap wrap">
      <button class="btn brass sm" id="expAll">Export all (${S.chars.length})</button>
      <button class="btn ghost sm" id="impAll">Import heroes</button>
      <input type="file" id="impFile" accept="application/json" style="display:none">
    </div>
    <div class="divider"></div>
    <h3>Features</h3>
    <div class="small" style="color:var(--tx2)">
      <div class="kv"><span class="k">Builder</span><span class="v">11 classes, 23 ancestries, 24 backgrounds, stat arrays, skills, gear</span></div>
      <div class="kv"><span class="k">Sheet</span><span class="v">live HP/HD/mana/Wounds, conditions, saves, skills, attacks</span></div>
      <div class="kv"><span class="k">Progression</span><span class="v">full 1–20 tables for every class, real features at each level</span></div>
      <div class="kv"><span class="k">Compendium</span><span class="v">spells, utility spells, equipment, magic items, conditions, boons, rules</span></div>
      <div class="kv"><span class="k">Dice</span><span class="v">exploding crits, advantage, KEY expressions, checks &amp; saves</span></div>
      <div class="kv"><span class="k">PWA</span><span class="v">installable, offline service worker, local-only data</span></div>
    </div>
  </div>`;
  v.querySelector("#expAll").onclick=()=>{
    const blob=new Blob([JSON.stringify(S.chars,null,2)],{type:"application/json"});
    const a=document.createElement("a");a.href=URL.createObjectURL(blob);a.download="nimble-heroes.json";a.click();toast("Exported.")};
  v.querySelector("#impAll").onclick=()=>$("#impFile").click();
  v.querySelector("#impFile").onchange=e=>{const f=e.target.files[0];if(!f)return;
    const r=new FileReader();r.onload=()=>{try{const arr=JSON.parse(r.result);
      if(Array.isArray(arr)){S.chars=S.chars.concat(arr.filter(x=>x.id&&!S.chars.some(y=>y.id===x.id)));save();toast("Imported "+arr.length+" heroes.");render()}}catch(err){toast("Invalid file.")}};
    r.readAsText(f)};
  const tg=v.querySelector("#dice3dToggle");
  if(tg)tg.onchange=()=>{if(window.Dice3D){window.Dice3D.setEnabled(tg.checked);toast(window.Dice3D.enabled?"3D dice on":"3D dice off — using 2D dice.")}};
  const tb=v.querySelector("#dice3dTest");
  if(tb)tb.onclick=async()=>{if(!window.Dice3D)return;window.Dice3D.setEnabled(true);const vals=await window.Dice3D.rollValues("2d6");toast(vals&&vals.length?"3D roll: "+vals.join(" + ")+( " = "+vals.reduce((a,b)=>a+b,0) ):"3D unavailable — using 2D dice.")};
};

/* =====================================================================
   INIT / PWA
   ===================================================================== */
function bind(){
  document.body.addEventListener("click",e=>{
    if(e.target.closest("#navAbout")){go("about");return}
    const nv=e.target.closest("[data-route]");if(nv){routeFrom(nv);return}
    if(e.target===$("#modalBg"))closeModal();
  });
  window.addEventListener("hashchange",()=>{const h=location.hash.replace("#","");
    if(h&&["dashboard","builder","dice","compendium","about"].includes(h))go(h)});
  let deferred=null;
  window.addEventListener("beforeinstallprompt",e=>{e.preventDefault();deferred=e;
    setTimeout(()=>{if(!localStorage.getItem("nimble.installDismissed"))$("#install").classList.add("on")},1200)});
  const ia=$("#installAccept");if(ia)ia.onclick=async()=>{$("#install").classList.remove("on");
    if(deferred){deferred.prompt();await deferred.userChoice;deferred=null}};
  const idis=$("#installDismiss");if(idis)idis.onclick=()=>{$("#install").classList.remove("on");localStorage.setItem("nimble.installDismissed","1")};
  if("serviceWorker" in navigator){navigator.serviceWorker.register("sw.js").catch(()=>{})}
}
function init(){
  load();bind();
  const bc=$("#brandCrest");if(bc)bc.innerHTML=ICONS.crest;
  const h=location.hash.replace("#","");
  if(h&&["dashboard","builder","dice","compendium","about"].includes(h))S.route=h;
  render();
}
document.addEventListener("DOMContentLoaded",init);
})();
