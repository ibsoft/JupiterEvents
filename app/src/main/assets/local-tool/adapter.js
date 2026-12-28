/* JupiterEvents local host integration. Original HTML, scripts and textures are bundled in the APK. */
(() => {
  'use strict';
  // Native Settings owns language/night mode; the original controls own the observing site.
  const chromeStyle = document.createElement('style');
  chromeStyle.textContent = `
    /* Keep mobile navigation geometry stable while the original scroll listener runs. */
    html:not(.jupiterEvents):not(.jupiterControls):not(.jupiterForecast){--navH:var(--jupiterNavHeight,48px)!important}
    #pevNav,#pevNav.hid{transform:none!important;transition:none!important}
    #jnPanel>h2{display:grid!important;grid-template-columns:minmax(0,1fr) auto;gap:6px 10px;align-items:baseline}
    #jnPanel>h2>br{display:none!important}
    #jnH{grid-column:1;min-width:0}
    #jupiterNightDate{grid-column:2;font-size:12px;font-weight:400;color:var(--muted);white-space:nowrap}
    #jnPanel #jnTitle{grid-column:1/-1;display:block!important;margin:0!important;font-weight:400;line-height:1.55}
    #jnPanel #jnNow{grid-column:1/-1;justify-self:start;margin:0!important}
    #jnPanel #jnNow[style*="visibility: hidden"]{display:none!important}
    #sec-ce-soir .jnslider{position:relative!important;top:auto!important}
    #pevNav .pvL,#pevNav .pvR{display:none!important}
    footer.foot,#sec-ce-soir>.pevSecH{display:none!important}
    #sec-ce-soir>.pevSecB{display:block!important}
    html:not(.jupiterEvents):not(.jupiterControls) #sec-phenomenes,
    html:not(.jupiterControls) #sec-reglages,
    html:not(.jupiterForecast) #sec-prochaines-nuits,
    #pevNav button[data-v="nuits"],
    #pevNav button[data-v="phen"],#pevNav button[data-v="regl"]{display:none!important}
    html.jupiterForecast{--navH:0px!important}
    html.jupiterForecast body>header,html.jupiterForecast #pevNav,html.jupiterForecast footer.foot,
    html.jupiterForecast .wrap>.pevSec:not(#sec-prochaines-nuits),html.jupiterForecast #sec-prochaines-nuits>.pevSecH{display:none!important}
    html.jupiterForecast #sec-prochaines-nuits>.pevSecB{display:block!important}
    html.jupiterControls{--navH:0px!important} html.jupiterControls,html.jupiterControls body{min-height:0!important;height:auto!important} html.jupiterControls #spBody{display:flex!important} html.jupiterControls .wrap{padding:0!important;margin:0!important} html.jupiterControls #siteMini{pointer-events:none}
    html.jupiterControls body>header,html.jupiterControls #pevNav,html.jupiterControls footer.foot,
    html.jupiterControls .wrap>.pevSec:not(#sec-reglages),html.jupiterControls #sec-reglages>.pevSecH{display:none!important}
    html.jupiterControls #sec-reglages>.pevSecB{display:block!important}
    html.jupiterEvents{--navH:0px!important}
    html.jupiterEvents body>header,html.jupiterEvents #pevNav,html.jupiterEvents footer.foot,
    html.jupiterEvents .wrap>.pevSec:not(#sec-phenomenes),
    html.jupiterEvents #sec-phenomenes>.pevSecH,
    html.jupiterEvents #sec-phenomenes>.pevSecB>:not(.jupiterCalendar):not(.jupiterList){display:none!important}
    html.jupiterEvents #sec-phenomenes>.pevSecB{display:block!important}
  `;
  document.head.appendChild(chromeStyle);
  localStorage.setItem('phemuObsShare', '0');
  if (!localStorage.getItem('phemuMobile')) localStorage.setItem('phemuMobile', '1');
  // The host's deliberate offline 403 is not evidence that a model lacks coverage.
  const originalFetch = window.fetch.bind(window);
  let forecastUntil = 0;
  window.fetch = (input, options) => {
    const url = new URL(typeof input === 'string' ? input : input.url, location.href);
    if (url.hostname === 'api.open-meteo.com' && Date.now() >= forecastUntil)
      return Promise.reject(new TypeError(jupiterText('Forecast refresh required')));
    return originalFetch(input, options);
  };
  window.__localErrors = [];
  window.addEventListener('error', e => window.__localErrors.push(String(e.message)));
  const originalClick = HTMLAnchorElement.prototype.click;
  async function save(url, name) {
    try {
      const blob = await (await fetch(url)).blob();
      if (blob.size > 100 * 1024 * 1024) throw Error(jupiterText('Export exceeds 100 MB'));
      if (!LocalExport.begin(name || 'jupiter-export', blob.type || 'application/octet-stream')) throw Error(jupiterText('Another export is pending'));
      for (let offset = 0; offset < blob.size; offset += 32768) {
        const bytes = new Uint8Array(await blob.slice(offset, offset + 32768).arrayBuffer());
        let chunk = ''; for (const byte of bytes) chunk += String.fromCharCode(byte);
        if (!LocalExport.chunk(btoa(chunk))) throw Error(jupiterText('Export could not be written'));
      }
      LocalExport.finish();
    } catch (e) { LocalExport.cancel(); alert(String(e)); }
  }
  HTMLAnchorElement.prototype.click = function() {
    if (this.download && /^(blob:|data:)/.test(this.href)) { save(this.href, this.download); return; }
    originalClick.call(this);
  };
  document.addEventListener('click', e => {
    const a = e.target.closest && e.target.closest('a[download]');
    if (a && /^(blob:|data:)/.test(a.href)) { e.preventDefault(); save(a.href, a.download); }
  });
  // Only an explicit press of the original refresh control opens the network gate.
  document.addEventListener('click', e => {
    if (e.target.closest && e.target.closest('#wxRef,#jupiterRefresh')) {
      if (!LocalExport.allowForecast()) { e.preventDefault(); e.stopImmediatePropagation(); }
      else forecastUntil = Date.now() + 60000;
    }
  }, true);
  document.addEventListener('DOMContentLoaded', () => {
    const navigation = document.getElementById('pevNav');
    const measureNavigation = () => {
      const height = navigation ? navigation.getBoundingClientRect().height : 0;
      if (height > 0) document.documentElement.style.setProperty('--jupiterNavHeight',height+'px');
    };
    if (navigation) new ResizeObserver(measureNavigation).observe(navigation);
    measureNavigation();
    // Keep the title/date on one row; a hidden return-to-tonight button must not reserve space.
    const nightDate=document.createElement('span');nightDate.id='jupiterNightDate';
    document.getElementById('jnH').after(nightDate);
    window.jupiterFormatNightHeading=()=>{
      if(typeof JN==='undefined'||JN.A==null)return;
      const zone=TMODE==='ut'?'UTC':SITE.tz;
      const fmt=new Intl.DateTimeFormat(LANG,{timeZone:zone,day:'numeric',month:'short'});
      nightDate.textContent=fmt.formatRange(new Date(JN.A+3600000),new Date(JN.A+DAY-3600000));
      const subtitle=document.getElementById('jnTitle');
      if(subtitle.textContent.startsWith('— '))subtitle.textContent=subtitle.textContent.split(' · ').slice(1).join(' · ');
    };
    const setNight=window.jnSet;
    if(typeof setNight==='function')window.jnSet=function(...args){const result=setNight.apply(this,args);jupiterFormatNightHeading();return result;};
    jupiterFormatNightHeading();
    const tonightBody = document.querySelector('#sec-ce-soir>.pevSecB');
    const conditions = document.getElementById('tonPanel');
    if (tonightBody && conditions) tonightBody.appendChild(conditions);
    const drawForecast = window.renderWx;
    if (typeof drawForecast === 'function') window.renderWx = function(loading) {
      if (Date.now() >= forecastUntil && !wxValid())
        WXERR = ({fr:'Prévisions enregistrées indisponibles. Ouvrez Météo et actualisez les prévisions.',es:'No hay pronóstico guardado. Abre Tiempo y actualiza el pronóstico.'})[LANG] || jupiterText('No saved forecast. Open Weather and refresh the forecast.');
      return drawForecast(loading);
    };
    const loadForecast = window.wxLoad;
    if (typeof loadForecast === 'function') window.wxLoad = function(force) {
      if (Date.now() >= forecastUntil) { renderWx(); return Promise.resolve(); }
      return loadForecast(force);
    };
    const forecastPanel = document.getElementById('wxPanel');
    if (forecastPanel) {
      const toolbar = document.createElement('div'); toolbar.style.marginBottom='14px';
      const siteLabel = document.createElement('p'); siteLabel.id='jupiterForecastSite';
      siteLabel.textContent = SITE.name+' · '+SITE.lat.toFixed(4)+'°, '+SITE.lon.toFixed(4)+'° · '+SITE.tz;
      const refresh = document.createElement('button'); refresh.id='jupiterRefresh'; refresh.className='btn';
      refresh.textContent=({fr:'↻ Actualiser les prévisions',es:'↻ Actualizar pronóstico'})[LANG]||jupiterText('↻ Refresh forecasts');
      refresh.onclick=()=>wxLoad(true);
      toolbar.append(siteLabel,refresh); forecastPanel.prepend(toolbar);
    }
    renderWx();
    // Retain original filters/feature controls in the app Settings destination.
    const settings = document.querySelector('#sec-reglages>.pevSecB');
    const methods = settings && settings.querySelector('.methods');
    if (settings) ['sitePanel','fltPanel','spotPanel'].forEach(id => {
      const panel = document.getElementById(id);
      if (panel) settings.insertBefore(panel,methods);
    });
    const persistSite=window.saveSite;
    if(typeof persistSite==='function')window.saveSite=function(){persistSite();LocalExport.observingSite(JSON.stringify(SITE));const label=document.getElementById('jupiterForecastSite');if(label)label.textContent=SITE.name+' · '+SITE.lat.toFixed(4)+'°, '+SITE.lon.toFixed(4)+'° · '+SITE.tz;};
    LocalExport.observingSite(JSON.stringify(SITE));
    if(settings)new ResizeObserver(()=>{if(window.jupiterSection==='controls')LocalExport.controlsSize(Math.ceil(settings.getBoundingClientRect().height+24));}).observe(settings);
    // Hidden Tonight canvases must not render at zero width while Events is focused.
    const drawNight = window.jnDraw;
    if (typeof drawNight === 'function') window.jnDraw = function(...args) {
      if (document.documentElement.classList.contains('jupiterEvents') || document.documentElement.classList.contains('jupiterControls') || document.documentElement.classList.contains('jupiterForecast')) return;
      return drawNight.apply(this,args);
    };
    const footer = document.querySelector('footer.foot');
    if (!footer) return;
    const addCredit = () => {
      const lang = new URLSearchParams(location.search).get('lang') || 'en';
      const and = ({fr:'et',es:'y',el:'και'})[lang] || 'and';
      footer.querySelectorAll('b').forEach(b => {
        if (b.textContent.trim() === 'Xavier Meex') b.textContent = 'Xavier Meex ' + and + ' Ioannis (Yannis) A. Bouhras';
      });
    };
    new MutationObserver(addCredit).observe(footer, {childList:true,subtree:true,characterData:true});
    addCredit();
  });
  window.jupiterShow = view => {
    if (typeof pevView !== 'function') return;
    window.jupiterSection = view;
    const events = view === 'calendar' || view === 'list';
    const controls = view === 'controls';
    const forecast = view === 'forecast';
    const focused = events || controls || forecast;
    document.getElementById('chart').closest('.panel').classList.add('jupiterCalendar');
    document.getElementById('tbl').closest('.panel').classList.add('jupiterList');
    if (focused && typeof jnStopPlay === 'function') jnStopPlay();
    document.documentElement.classList.toggle('jupiterEvents',events);
    document.documentElement.classList.toggle('jupiterControls',controls);
    document.documentElement.classList.toggle('jupiterForecast',forecast);
    if (forecast || !focused) requestAnimationFrame(() => { if(typeof renderWx === 'function') renderWx(); window.dispatchEvent(new Event('jupiterForecastVisible')); });
    if (!focused) requestAnimationFrame(() => { if(typeof jnDraw === 'function') jnDraw(); });
    if (forecast) { pevView('nuits'); scrollTo({top:0,behavior:'instant'}); return; }
    if (controls) { pevView('regl'); scrollTo({top:0,behavior:'instant'}); requestAnimationFrame(()=>LocalExport.controlsSize(Math.ceil(document.querySelector('#sec-reglages>.pevSecB').getBoundingClientRect().height+24))); return; }
    if (view === 'calendar' || view === 'list') {
      pevView('phen');
      requestAnimationFrame(() => {
        const target = document.getElementById(view === 'calendar' ? 'chart' : 'tbl').closest('.panel');
        const nav = document.getElementById('pevNav');
        scrollTo({top:Math.max(0,target.getBoundingClientRect().top + scrollY - nav.getBoundingClientRect().height - 8),behavior:'instant'});
      });
      return;
    }
    pevView('soir');
    if (view === 'events') requestAnimationFrame(() => {
      const timeline = document.getElementById('jnEv');
      const controls = document.getElementById('jnSl').parentElement;
      const nav = document.getElementById('pevNav');
      const top = timeline.getBoundingClientRect().top + scrollY - controls.getBoundingClientRect().height - nav.getBoundingClientRect().height - 24;
      scrollTo({top:Math.max(0,top),behavior:'instant'});
    });
  };
  window.print = () => LocalExport.printPage();
})();
