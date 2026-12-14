
(function(){
  var KEY='algo-guide-watched';
  function load(){try{return JSON.parse(localStorage.getItem(KEY)||'{}')}catch(e){return {}}}
  function save(o){try{localStorage.setItem(KEY,JSON.stringify(o))}catch(e){}}
  var st=load();
  document.querySelectorAll('input[data-id]').forEach(function(c){
    c.checked=!!st[c.dataset.id];
    c.addEventListener('change',function(){var s=load();if(c.checked)s[c.dataset.id]=1;else delete s[c.dataset.id];save(s);
      document.querySelectorAll('input[data-id="'+c.dataset.id+'"]').forEach(function(o){o.checked=c.checked});});
  });
})();
