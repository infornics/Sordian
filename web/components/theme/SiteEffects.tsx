// @ts-nocheck
"use client";

import { useEffect } from "react";

/* The page's interactions, ported as-is from the approved HTML. */
export default function SiteEffects() {
  useEffect(() => {
    const ac = new AbortController();
    const { signal } = ac;
const $=id=>document.getElementById(id),root=document.documentElement;
const store={get(){try{return localStorage.getItem('theme')}catch{return null}},set(v){try{localStorage.setItem('theme',v)}catch{}}};
if(store.get())root.dataset.theme=store.get();
$('theme').onclick=()=>{const d=root.dataset.theme?root.dataset.theme==='dark':matchMedia('(prefers-color-scheme: dark)').matches;root.dataset.theme=d?'light':'dark';store.set(root.dataset.theme)};
const nav=$('nav'),menu=$('menu'),setMenu=o=>{nav.classList.toggle('open',o);menu.setAttribute('aria-expanded',o)};
menu.onclick=()=>setMenu(!nav.classList.contains('open'));
nav.onclick=()=>setMenu(false);
addEventListener('keydown',e=>{if(e.key==='Escape')setMenu(false)},{signal});
addEventListener('scroll',()=>$('hd').classList.toggle('s',scrollY>4),{passive:true,signal});
document.addEventListener('pointerdown',e=>{const b=e.target.closest('.btn');if(!b)return;b.classList.add('down');const up=()=>{b.classList.remove('down');removeEventListener('pointerup',up);removeEventListener('pointercancel',up)};addEventListener('pointerup',up,{signal});addEventListener('pointercancel',up,{signal})},{signal});
const S=[
['Accepted','git push origin feature/refunds','A fast-forward update to an unprotected branch is forwarded. Success is reported after GitHub confirms it','feature/refunds',180,860,'ok'],
['Rejected','git push origin main','main is protected. Nothing is forwarded. Push a feature branch and open a pull request',"feature/refunds",90,626,'bad'],
['Rejected','git push --force origin feature/refunds','The update is not a fast-forward, so the branch on GitHub stays as it is. Fetch, integrate and push again','feature/refunds',180,626,'bad'],
['Rejected','git push origin --delete release/2.4','Branch deletion is denied by default','release/2.4',180,626,'bad'],
['Not eligible','merge pull request into main','Required approvals are missing for the current revision, so the service does not merge','feature/refunds',90,626,'bad']];
/* critically damped spring (response 0.4s); retargets from live position and velocity */
const k=Math.pow(2*Math.PI/.4,2)/2.5,c=2*Math.sqrt(k);
let x=340,y=180,vx=0,vy=0,tx=340,ty=180,last=0,raf=0,cur=S[0];
const reduce=matchMedia('(prefers-reduced-motion: reduce)');
const draw=()=>{$('dot').setAttribute('transform',`translate(${x} ${y})`)};
const settle=()=>{const col=`var(--${cur[6]})`;const rg=$('ring');rg.style.stroke=col;rg.classList.remove('hit');rg.getBoundingClientRect();rg.classList.add('hit');$('core').style.fill=col;$('v').style.color=col};
function tick(t){const dt=Math.min((t-last)/1000,.032);last=t;
 vx+=(k*(tx-x)-c*vx)*dt;vy+=(k*(ty-y)-c*vy)*dt;x+=vx*dt;y+=vy*dt;draw();
 if(Math.abs(tx-x)+Math.abs(ty-y)<1&&Math.abs(vx)+Math.abs(vy)<8){x=tx;y=ty;vx=vy=0;draw();settle();raf=0;return}
 raf=requestAnimationFrame(tick)}
function go(i){cur=S[i];const[v,cmd,why,ref,ly,end]=cur;
 $('v').textContent=v;$('v').style.color='#fafaf9';$('core').style.fill='#fff';$('cmd').textContent=cmd;$('why').textContent=why;$('ref').textContent=ref;
 $('gm').setAttribute('transform',`translate(660 ${ly})`);
 document.querySelectorAll('[data-i]').forEach(b=>b.setAttribute('aria-pressed',b.dataset.i==i));
 tx=end;ty=ly;
 if(reduce.matches){x=tx;y=ty;draw();settle();return}
 if(!raf){last=performance.now();raf=requestAnimationFrame(tick)}}
document.querySelectorAll('[data-i]').forEach(b=>b.onclick=()=>{if(!raf){x=340;y=S[b.dataset.i][4];vx=vy=0}go(+b.dataset.i)});
const mq=matchMedia('(max-width:560px)'),fit=()=>document.querySelector('svg.g').setAttribute('viewBox',mq.matches?'300 0 600 250':'0 0 1040 250');mq.addEventListener('change',fit,{signal});fit();

const calm=matchMedia('(prefers-reduced-motion: reduce)');
/* dot field lit by the pointer; draws only when something changes */
const cv=$('field'),g=cv.getContext('2d');let px=innerWidth*.72,py=180,q=0;
function paint(){q=0;const w=cv.clientWidth,h=cv.clientHeight,d=Math.min(devicePixelRatio,2);if(cv.width!==w*d){cv.width=w*d;cv.height=h*d}g.setTransform(d,0,0,d,0,0);g.clearRect(0,0,w,h);
const dark=getComputedStyle(root).colorScheme.includes('dark');
for(let y=14;y<h;y+=28)for(let x=14;x<w;x+=28){const f=Math.max(0,1-Math.hypot(x-px,y-py)/340);g.fillStyle=f>0?`rgba(240,177,0,${.18+f*.75})`:dark?'rgba(255,255,255,.09)':'rgba(0,0,0,.09)';g.beginPath();g.arc(x,y,1+f*1.8,0,7);g.fill()}}
const ask=()=>{q||=requestAnimationFrame(paint)};
addEventListener('resize',ask,{signal});const mo=new MutationObserver(ask);mo.observe(root,{attributes:true});matchMedia('(prefers-color-scheme: dark)').addEventListener('change',ask,{signal});ask();document.fonts?.ready.then(ask);
addEventListener('pointermove',e=>{if(calm.matches||e.pointerType!=='mouse')return;const b=cv.getBoundingClientRect();px=e.clientX-b.left;py=e.clientY-b.top;ask();
 const c=e.target.closest?.('.rows>div,.plan');if(c){const r=c.getBoundingClientRect();c.style.setProperty('--mx',e.clientX-r.left+'px');c.style.setProperty('--my',e.clientY-r.top+'px')}},{signal});
const st=$('stage');st.addEventListener('pointermove',e=>{if(calm.matches||e.pointerType!=='mouse'||e.target.closest('.tries'))return;const r=st.getBoundingClientRect();st.style.setProperty('--ry',((e.clientX-r.left)/r.width-.5)*3+'deg');st.style.setProperty('--rx',(.5-(e.clientY-r.top)/r.height)*3+'deg')},{signal});
st.addEventListener('pointerleave',()=>{st.style.setProperty('--rx','0deg');st.style.setProperty('--ry','0deg')},{signal});
$('copy').onclick=async e=>{const t=[...document.querySelector('.term pre').textContent.split('\n')].filter(l=>l.startsWith('git')).join('\n');try{await navigator.clipboard.writeText(t);e.target.textContent='Copied'}catch{e.target.textContent='Select and copy'}setTimeout(()=>e.target.textContent='Copy commands',1800)};
let io;
if('IntersectionObserver'in window&&!calm.matches){io=new IntersectionObserver(es=>es.forEach(e=>{if(!e.isIntersecting)return;io.unobserve(e.target);if(e.target.tagName==='OL')[...e.target.children].forEach((l,i)=>setTimeout(()=>l.classList.add('on'),i*350));else{e.target.classList.add('in');setTimeout(()=>e.target.classList.remove('rv','in'),800)}}),{threshold:.2});
document.querySelectorAll('.rows>div,.plan,.term').forEach(el=>{el.classList.add('rv');io.observe(el)});document.querySelectorAll('ol').forEach(o=>io.observe(o))}else document.querySelectorAll('ol li').forEach(l=>l.classList.add('on'));
draw();go(0);
    return () => {
      ac.abort();
      mo.disconnect();
      io?.disconnect();
      cancelAnimationFrame(raf);
      cancelAnimationFrame(q);
      document.querySelectorAll(".rv").forEach((el) => el.classList.remove("rv", "in"));
    };
  }, []);

  return null;
}
