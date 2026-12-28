/* App-owned bridge from the preserved UTC catalogue to the original local UI. */
(() => {
 'use strict';
 const START=Date.UTC(2026,0,1), END=Date.UTC(2031,0,1);
 window.jupiterPrepareCatalogue=()=>{
  const node=document.getElementById('data'),data=JSON.parse(node.textContent);
  window.jupiterOriginalSeason=[data.meta.T0,data.meta.T0+data.meta.NDAYS*86400000];
  data.meta.T0=START;data.meta.NDAYS=(END-START)/86400000+1; // include the final UTC day across local noon boundaries
  node.textContent=JSON.stringify(data);
 };
 document.addEventListener('DOMContentLoaded',()=>{
  const phaseNames={el:{Ingress:'είσοδος',Egress:'έξοδος',Disappearance:'εξαφάνιση',Reappearance:'επανεμφάνιση',Partial:'μερική',Total:'ολική',Annular:'δακτυλιοειδής',Penumbral:'παρασκιάς'},en:{Ingress:'ingress',Egress:'egress',Disappearance:'disappearance',Reappearance:'reappearance',Partial:'partial',Total:'total',Annular:'annular',Penumbral:'penumbral'},fr:{Ingress:'entrée',Egress:'sortie',Disappearance:'disparition',Reappearance:'réapparition',Partial:'partielle',Total:'totale',Annular:'annulaire',Penumbral:'pénombre'},es:{Ingress:'entrada',Egress:'salida',Disappearance:'desaparición',Reappearance:'reaparición',Partial:'parcial',Total:'total',Annular:'anular',Penumbral:'penumbral'}};
  const tr=(en,fr,es)=>LANG==='fr'?fr:LANG==='es'?es:jupiterText(en);
  const phase=p=>(phaseNames[LANG]||phaseNames.en)[p]||p;
  const name=n=>n===599?jupiterText('Jupiter'):NAMES[n-500];
  const records=window.jupiterCatalogueTsv.trim().split('\n').filter(l=>l&&!l.startsWith('#')).map((l,index)=>{
   const p=l.split('\t'),mutual=p[7]==='1',a=+p[3],b=+p[4],type=p[5];
   const record={index,begin:p[0],end:p[1],maximum:p[2],a,b,type,phase:p[6],mutual};
   return {id:0,k:'CT',official:record,s:(a===599?b:a)-500,sh:type==='Shadow'||type==='Eclipse',t1:Date.parse(p[0]),t2:Date.parse(p[1]),tm:Date.parse(p[2]),dur:(Date.parse(p[1])-Date.parse(p[0]))/60000,src:'SE-OP/LTE',srcd:'SE-OP/LTE · INPOP19a / NOE-5-2021 · geocentric UTC',mutIn:[],...(p[8]?{imp:+p[8]}:{}),...(p[9]?{df:+p[9]}:{})};
  });
  window.jupiterOfficialEvents=records;
  const isOfficial=e=>!!e?.official;
  const code=e=>({Transit:'TR',Shadow:'SH',Occultation:'OC',Eclipse:'EC'})[e.official.type]+(e.official.mutual?' ('+phase(e.official.phase)+')':'.'+e.official.phase[0]);
  const eventTitle=e=>{
   const r=e.official;
   if(r.mutual)return `${code(e)} · ${name(r.a)} → ${name(r.b)}`;
   const kind={Transit:tr('Transit','Transit','Tránsito'),Shadow:tr('Shadow transit','Transit d’ombre','Tránsito de sombra'),Occultation:tr('Occultation by Jupiter','Occultation par Jupiter','Ocultación por Júpiter'),Eclipse:tr('Eclipse by Jupiter','Éclipse par Jupiter','Eclipse por Júpiter')}[r.type];
   return `${code(e)} · ${name(r.a===599?r.b:r.a)} · ${kind} · ${phase(r.phase)}`;
  };
  const attach=()=>{for(const e of records){e.id=EV.length;EV.push(e);}};
  const build=window.buildGTR;window.buildGTR=function(){build();attach();};attach();
  // Calendar coverage is longer than the original high-detail geometry season.
  window.pevSeason=ts=>ts>=window.jupiterOriginalSeason[0]&&ts<=window.jupiterOriginalSeason[1];
  window.pevWin=()=>[nightStartOf(START+43200000),nightStartOf(END-43200000)];
  const oldSats=window.sats;window.sats=e=>isOfficial(e)?new Set([e.official.a,e.official.b].filter(n=>n!==599).map(n=>n-500)):oldSats(e);
  for(const key of ['title','titleHTML']){const old=window[key];window[key]=e=>isOfficial(e)?(key==='titleHTML'?escH(eventTitle(e)):eventTitle(e)):old(e);}
  const oldSeq=window.seqWorth;window.seqWorth=e=>!isOfficial(e)&&oldSeq(e);
  const oldPass=window.pass;window.pass=function(e,noVis){
   if(!isOfficial(e))return e.tm>=START&&e.tm<END&&(e.k==='GTR'||e.k==='DT')&&oldPass(e,noVis);
   const kind=e.official.type==='Transit'||e.official.type==='Shadow'?'TR':e.official.type==='Occultation'?'OC':e.official.mutual?'EC':'JE';
   const previous=e.k;e.k=kind;
   try{return oldPass(e,noVis);}finally{e.k=previous;}
  };
  const oldNight=window.jnEVs;window.jnEVs=A=>{
   const extras=oldNight(A).filter(e=>!isOfficial(e)&&(e.k==='GTR'||e.k==='DT'));
   return extras.concat(records.filter(e=>A==null||e.t2>=A-86400000&&e.t1<=A+2*86400000));
  };
  const color=e=>({Transit:'#4fd1c5',Shadow:'#2a9d92',Occultation:'#5aa9ff',Eclipse:'#ffa24a'})[e.official.type];
  const oldCol=window.jnEvCol;window.jnEvCol=e=>isOfficial(e)?color(e):oldCol(e);
  // Retain original bar drawing, hit targets, zoom, labels and sorting. Bars denote source contact phases.
  let listPage=0,listSignature='';
  for(const key of ['drawChart','renderTable']){
   const old=window[key];window[key]=function(...args){
    const fullShown=shown;
    if(key==='renderTable'){
     const signature=[FOCUS?.a,FOCUS?.b,sortKey,sortDir,shown.length,F.vis,[...F.types].join(),[...F.sats].join()].join('|');
     if(signature!==listSignature){listPage=0;listSignature=signature;}
     const fields={t1:e=>e.t1,dur:e=>e.dur,df:e=>e.df,imp:e=>e.imp,dl:dlOf},value=fields[sortKey]||fields.t1;
     fullShown.sort((a,b)=>{const x=value(a),y=value(b),nx=x==null||Number.isNaN(x),ny=y==null||Number.isNaN(y);return nx||ny?(nx&&ny?a.t1-b.t1:nx?1:-1):((x<y?-1:x>y?1:0)*sortDir||a.t1-b.t1);});
     listPage=Math.min(listPage,Math.max(0,Math.ceil(fullShown.length/100)-1));shown=fullShown.slice(listPage*100,(listPage+1)*100);
    }
    const contacts=shown.filter(isOfficial);contacts.forEach(e=>e.k=e.official.mutual?(e.official.type==='Occultation'?'OC':'EC'):'TR');
    try{return old(...args);}finally{
     contacts.forEach(e=>e.k='CT');
     shown=fullShown;
     if(key==='renderTable')updatePager();
     if(key==='renderTable')document.querySelectorAll('#tbl tr[data-id]').forEach(row=>{const e=EV[+row.dataset.id];if(isOfficial(e)){const tag=row.querySelector('.tag');if(tag){tag.textContent=code(e);tag.style.color=color(e);}}});
    }
   };
  }
  function updatePager(){
   let pager=document.getElementById('jupiterListPages');if(!pager){pager=document.createElement('div');pager.id='jupiterListPages';pager.className='jupiterYears';document.getElementById('tbl').closest('.panel').appendChild(pager);}
   pager.replaceChildren();const info=document.createElement('span');info.textContent=`${shown.length?listPage*100+1:0}–${Math.min((listPage+1)*100,shown.length)} / ${shown.length}`;
   const prev=document.createElement('button'),next=document.createElement('button');prev.className=next.className='btn';prev.textContent='‹';next.textContent='›';prev.disabled=listPage===0;next.disabled=(listPage+1)*100>=shown.length;
   prev.onclick=()=>{listPage--;renderTable();};next.onclick=()=>{listPage++;renderTable();};pager.append(prev,info,next);
   document.getElementById('count').textContent=' — '+shown.length+' '+tr('events','événements','eventos');
  }
  const oldIcs=window.icsEvent;window.icsEvent=e=>!isOfficial(e)?oldIcs(e):[
   'BEGIN:VEVENT','UID:jupiterevents-seop-'+e.official.index+'-'+e.t1+'@local','DTSTAMP:'+icsT(Date.now()),'DTSTART:'+icsT(e.t1),'DTEND:'+icsT(e.t2),'SUMMARY:'+eventTitle(e),'DESCRIPTION:SE-OP/LTE geocentric UTC contact phase. Maximum '+e.official.maximum,'END:VEVENT'].join('\r\n');
  const exportEvents=items=>dlBlob(['BEGIN:VCALENDAR','VERSION:2.0','PRODID:-//JupiterEvents 2026-2030//EN',...items.map(icsEvent),'END:VCALENDAR'].join('\r\n'),'JupiterEvents-2026-2030.ics','text/calendar');
  document.getElementById('icsAllBtn').onclick=()=>exportEvents(shown);
  const oldDetail=window.openDetail;
  window.openDetail=function(e,...args){
   if(!isOfficial(e))return oldDetail(e,...args);
   const dialog=document.createElement('dialog');dialog.className='jupiterContactDialog';
   const local=ts=>fDate(ts)+' · '+fTime(ts,true);
   dialog.innerHTML=`<h2>${escH(eventTitle(e))}</h2><p>${escH(SITE.name)} · ${escH(SITE.tz)}</p><div class="jupiterContactTimes">${[[tr('Begin','Début','Inicio'),e.t1],[tr('Maximum','Maximum','Máximo'),e.tm],[tr('End','Fin','Fin'),e.t2]].map(([label,ts])=>`<div><b>${label}</b><p>${escH(local(ts))}<br><small>${new Date(ts).toISOString()} UTC</small></p></div>`).join('')}</div><p>${escH(e.srcd)}</p><p>${escH(tr('Times describe this contact phase, not the complete transit or eclipse. Visibility uses the observing site; contact times are geocentric.','Les heures décrivent cette phase de contact, pas le transit ou l’éclipse complet. Visibilité locale ; contacts géocentriques.','Las horas describen esta fase de contacto, no todo el tránsito o eclipse. Visibilidad local; contactos geocéntricos.'))}</p><p>${escH(e.v.t)} · ${jupiterText('Jupiter')} ${e.jup[1]}° · ${tr('Sun','Soleil','Sol')} ${e.sun[1]}°</p><div class="jupiterContactButtons"><button class="btn" data-action="night">▶ ${tr('Night animation (illustration)','Animation de la nuit (illustration)','Animación nocturna (ilustración)')}</button><button class="btn" data-action="export">ICS</button><button class="btn" data-action="close">✕ ${tr('Close','Fermer','Cerrar')}</button></div>`;
   document.body.appendChild(dialog);dialog.addEventListener('close',()=>dialog.remove());dialog.querySelector('[data-action=close]').onclick=()=>dialog.close();dialog.querySelector('[data-action=export]').onclick=()=>exportEvents([e]);
   dialog.querySelector('[data-action=night]').onclick=()=>{dialog.close();openNight(nightStartOf(e.tm));sl.value=(e.tm-WIDE[0])/60000;drawDetail();document.getElementById('dNote').textContent=tr('Orbital illustration. Exact catalogue contacts are listed separately; this animation does not validate contact geometry or photometry.','Illustration orbitale. Contacts du catalogue séparés ; cette animation ne valide ni la géométrie des contacts ni la photométrie.','Ilustración orbital. Contactos del catálogo separados; la animación no valida la geometría ni la fotometría.');};
   dialog.showModal();
  };
  const style=document.createElement('style');style.textContent='.jupiterContactDialog{width:min(90vw,720px);max-height:85vh;overflow:auto;background:#111b2c;color:#e8eef8;border:1px solid #536788;border-radius:16px;padding:20px}.jupiterContactDialog::backdrop{background:#000b}.jupiterContactDialog p{line-height:1.55}.jupiterContactTimes{display:grid;gap:8px}.jupiterContactTimes>div{background:#1b2940;padding:10px;border-radius:8px}.jupiterContactTimes p{margin:4px 0}.jupiterContactButtons{display:flex;gap:8px;flex-wrap:wrap}.jupiterYears{display:flex;gap:8px;flex-wrap:wrap;margin:8px 0}.jupiterCatalogueNote{font-size:12px;color:#aabed5;line-height:1.5}';document.head.appendChild(style);
  for(const id of ['dFrom','dTo','fFrom','fTo']){const field=document.getElementById(id);if(field){field.min='2026-01-01';field.max='2030-12-31';}}
  const panel=document.getElementById('chart').closest('.panel'),years=document.createElement('div');years.className='jupiterYears';
  for(let year=2026;year<=2030;year++){const button=document.createElement('button');button.className='btn';button.textContent=String(year);button.dataset.year=year;button.onclick=()=>{document.getElementById('zoom').value='custom';setFocus({a:Date.UTC(year,0,1),b:Date.UTC(year+1,0,1),nd:(Date.UTC(year+1,0,1)-Date.UTC(year,0,1))/DAY+1,custom:true});};years.appendChild(button);}panel.prepend(years);
  const note=tr('2026–2030 · SE-OP/LTE official contacts. Each bar is a contact phase (ingress, egress, disappearance or reappearance), or a mutual event. GRS and feature transits are model estimates.','2026–2030 · Contacts officiels SE-OP/LTE. Chaque barre représente une phase de contact ou un phénomène mutuel. GTR et formations : estimations du modèle.','2026–2030 · Contactos oficiales SE-OP/LTE. Cada barra es una fase de contacto o un fenómeno mutuo. GRS y rasgos: estimaciones del modelo.');
  for(const target of [panel,document.getElementById('jnEv')]){const n=document.createElement('p');n.className='jupiterCatalogueNote';n.textContent=note;if(target===panel)years.after(n);else target.after(n);}
  document.title='JupiterEvents · 2026–2030';
  const heading=document.querySelector('header h1');if(heading)heading.textContent=tr('Jupiter events · 2026–2030','Phénomènes de Jupiter · 2026–2030','Fenómenos de Júpiter · 2026–2030');
  if(localStorage.getItem('jupiterCatalogue2030')!=='1'){
   F.types.add('TR');F.types.add('JE');fFrom.value='2026-01-01';fTo.value='2030-12-31';saveF();localStorage.setItem('jupiterCatalogue2030','1');
   document.querySelectorAll('[data-v="TR"],[data-v="JE"]').forEach(el=>{if(el.classList.contains('chip'))el.classList.add('on');});
  }
  records.forEach(visEv);if(!FOCUS)setFocus(focusRange(7),true);else{shown=computeShown();renderTable();drawChart();}if(JN.A!=null){jnSet(JN.A,true);jnDraw();}
 });
})();
