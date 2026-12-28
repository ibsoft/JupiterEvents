/* Local language extension. The original source asset is preserved unchanged. */
window.jupiterPrepareLanguage=()=>{
 const node=document.getElementById('i18n'),messages=JSON.parse(node.textContent);
 messages.el=window.jupiterGreek;node.textContent=JSON.stringify(messages);
};
window.jupiterText=text=>typeof LANG!=='undefined'&&LANG==='el'?(window.jupiterGreekText[text]||text):text;
