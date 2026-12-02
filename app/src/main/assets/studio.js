"use strict";
const screen = document.querySelector("#screen");
const drawer = document.querySelector("#drawer");
const menu = document.querySelector("#menu");
const tabs = [["home","⌂","Home"],["services","▦","Services"],["designs","▧","Designs"],["contact","✆","Contact"]];
const defaultDraft = {business:"",note:"",kind:"website",design:"bakery",extras:[]};
let draft = {...defaultDraft};
try { Object.assign(draft, JSON.parse(localStorage.getItem("projectDraft") || "{}")); } catch {}
function save() {
  try { localStorage.setItem("projectDraft", JSON.stringify(draft)); } catch {}
}
function escapeText(value) {
  const node = document.createElement("div");
  node.textContent = value;
  return node.innerHTML.replace(/"/g,"&quot;");
}
function anchor(url, label, cls="cta") {
  return '<a class="'+cls+'" href="#'+url+'">'+label+'</a>';
}
function designBy(id) { return designs.find(item=>item.id===id) || designs[0]; }
function pkgBy(key) { return Object.hasOwnProperty.call(packages,key) ? key : "website"; }
function options(items, selected) {
  return items.map(([value,label])=>'<option value="'+value+'"'+(value===selected?' selected':'')+'>'+label+'</option>').join("");
}
function home() {
  const tiles = Object.entries(packages).map(([key,p])=>anchor("services/"+key,"<span aria-hidden='true'>"+p.icon+"</span>"+p.name,"tile")).join("");
  return '<h1><i>Creative<br><em>Digital Solutions</em></i></h1><div class="tiles">'+tiles+'</div><a href="#demo/bakery/website" aria-label="Preview Sweet Bite bakery design"><div class="hero-art"></div></a><div class="dots" aria-hidden="true">● · ·</div>'+anchor("designs","View Designs →");
}
function services(key) {
  const entries = key ? [[pkgBy(key),packages[pkgBy(key)]]] : Object.entries(packages);
  return '<h1>Services &amp; fees</h1>'+entries.map(([id,p])=>'<article class="card"><h2>'+p.name+'</h2><p class="price">'+p.fee+'</p><p>'+p.details+'</p>'+anchor("designs/"+id,"Choose a design →","textlink")+'</article>').join("")+
    '<article class="card"><h2>Admin panel</h2><p>Manage your catalogue, bookings or orders. Select the owner tools you need when requesting a quote.</p><b>Priced by features</b></article>';
}
function gallery(key) {
  return '<h1>Design studio</h1><label for="package">Service</label><select id="package">'+options(Object.entries(packages).map(([id,p])=>[id,p.name]),key)+'</select><p></p><div class="grid">'+designs.map(d=>'<article class="card"><small>'+d.industry+'</small><h2>'+d.name+'</h2><p>'+d.headline+'</p>'+anchor("demo/"+d.id+"/"+key,"Try demo →","textlink")+'</article>').join("")+'</div>';
}
function demo(d,key) {
  return '<h1>'+d.name+'</h1><p>'+d.industry+' · '+packages[key].name+' demo</p><section class="sample"><strong>'+d.headline+'</strong><label for="sampleChoice">'+d.action+'</label><select id="sampleChoice">'+options(d.options.map(item=>[item,item]),d.options[0])+'</select><button class="secondary" id="try">Preview selection</button><output id="result" aria-live="polite"></output></section><article class="card"><h2>Project features</h2><p>Customer feature · '+d.extra+'</p><p>Admin panel · '+d.admin+'</p><b class="price">'+packages[key].fee+'</b></article>'+anchor("contact/"+d.id+"/"+key,"Select this design →");
}
function contact() {
  const d = designBy(draft.design);
  const extras = ["Admin panel",d.extra,"Push notifications","Online payment"];
  return '<h1>Discuss your project</h1><form id="enquiry"><label for="business">Your business name</label><input id="business" required maxlength="90" autocomplete="organization"><label for="service">Service</label><select id="service">'+options(Object.entries(packages).map(([id,p])=>[id,p.name]),draft.kind)+'</select><label for="design">Selected design</label><select id="design">'+options(designs.map(d=>[d.id,d.name+" · "+d.industry]),d.id)+'</select><p id="fee" class="price"></p><fieldset><legend>Optional features</legend>'+extras.map(x=>'<label class="check"><input type="checkbox" name="extra" value="'+x+'" '+(draft.extras.includes(x)?"checked":"")+'> '+x+'</label>').join("")+'</fieldset><label for="note">What would you like to change?</label><textarea id="note" maxlength="1200"></textarea><button class="cta">Prepare enquiry →</button></form><section id="ready" hidden><h2>Your enquiry</h2><textarea id="message" readonly aria-label="Enquiry message"></textarea><a id="send" class="cta">Share enquiry</a><p class="muted" id="hint"></p></section>';
}
const by = id=>document.getElementById(id);
function bindContact() {
  by("business").value=draft.business;
  by("note").value=draft.note;
  by("fee").textContent=packages[draft.kind].fee;
  const form=by("enquiry");
  form.oninput=()=>{
    const changed = draft.design!==by("design").value;
    draft={business:by("business").value,note:by("note").value,kind:by("service").value,
      design:by("design").value,extras:Array.from(form.querySelectorAll(":checked[name=extra]"),el=>el.value)};
    if(changed) draft.extras=draft.extras.filter(x=>!designs.some(d=>d.extra===x));
    save();
    if(changed){screen.innerHTML=contact();bindContact();by("design").focus();return;}
    by("fee").textContent=packages[draft.kind].fee;
    by("ready").hidden=true;
  };
  form.onsubmit=e=>{
    e.preventDefault();
    if(!draft.business.trim()){by("business").focus();return;}
    const design=designBy(draft.design), service=packages[draft.kind];
    const message=["Hello W Tech Digital Agency,","Business: "+draft.business.trim(),"Service: "+service.name,
      "Design: "+design.name+" ("+design.industry+")","Starting fee: "+service.fee,
      "Optional features: "+(draft.extras.join(", ")||"None selected"),
      "Requirements: "+(draft.note.trim()||"Please discuss with me."),"Please confirm the scope and final quote."].join("\n");
    by("message").value=message;
    const direct=/^[1-9]\d{7,14}$/.test(agencyWhatsApp);
    by("send").href=direct?"https://wa.me/"+agencyWhatsApp+"?text="+encodeURIComponent(message):"wtech://share?text="+encodeURIComponent(message);
    by("hint").textContent=direct?"Review and send your message in WhatsApp.":"Choose your W Tech contact in the share menu, or copy the message above.";
    by("send").onclick=async ev=>{
      if(direct || location.protocol==="file:" && location.pathname==="/android_asset/index.html") return;
      ev.preventDefault();
      if(navigator.share){try{await navigator.share({text:message});return;}catch{}}
      by("message").focus();by("message").select();
      by("hint").textContent="Copy this message and send it to W Tech.";
    };
    by("ready").hidden=false;
    by("ready").scrollIntoView({block:"center"});
  };
}
function closeMenu(){drawer.hidden=true;menu.setAttribute("aria-expanded","false");}
menu.onclick=()=>{drawer.hidden=!drawer.hidden;menu.setAttribute("aria-expanded",String(!drawer.hidden));};
drawer.innerHTML=tabs.map(([path,,label])=>anchor(path,label,"")).join("");
drawer.onclick=closeMenu;
function render(){
  const [page="home",id,key]=location.hash.slice(1).split("/");
  const section=page==="demo"?"designs":tabs.some(([p])=>p===page)?page:"home";
  document.querySelector("nav").innerHTML=tabs.map(([p,icon,label])=>'<a href="#'+p+'" '+(p===section?'aria-current="page"':'')+'><b aria-hidden="true">'+icon+'</b>'+label+'</a>').join("");
  closeMenu();
  if(page==="contact"){
    if(id){
      const selected=designBy(id).id;
      if(selected!==draft.design)draft.extras=draft.extras.filter(x=>!designs.some(d=>d.extra===x));
      draft.design=selected;draft.kind=pkgBy(key);save();
      history.replaceState(null,"","#contact");
    }
    screen.innerHTML=contact();bindContact();
  } else if(page==="demo"){
    const design=designBy(id);
    screen.innerHTML=demo(design,pkgBy(key));
    by("try").onclick=()=>{by("result").textContent="Demo selection: "+by("sampleChoice").value;};
  } else if(page==="designs"){
    screen.innerHTML=gallery(pkgBy(id));by("package").onchange=e=>{location.hash="designs/"+e.target.value;};
  } else if(page==="services"){screen.innerHTML=services(id);}
  else screen.innerHTML=home();
  window.scrollTo(0,0);
}
window.addEventListener("hashchange",render);
render();
