const API = (location.hostname === "127.0.0.1" || location.hostname === "localhost")
    ? "http://127.0.0.1:8080/api"
    : "/api";
async function request(path,opts={}){const r=await fetch(API+path,{credentials:"include",...opts,headers:{"Content-Type":"application/json",...(opts.headers||{})}});const d=await r.json().catch(()=>({message:"Server error"}));if(!r.ok)throw Error(d.message||"Request failed");return d;}
async function loadMe(){try{const d=await request("/auth/me");document.getElementById("userName").textContent=d.name;document.getElementById("points").textContent=d.demoPoints+" pts";}catch(e){location.href="index.html";}}
loadMe();
document.getElementById("logout").onclick=async()=>{try{await request("/auth/logout",{method:"POST"});}finally{location.href="index.html";}};
document.getElementById("spinGame").onclick=async()=>{try{const d=await request("/games/spin",{method:"POST",body:"{}"});alert(d.message+"\nDemo points: "+d.demoPoints);loadMe();}catch(e){alert(e.message);}};
document.getElementById("numberGame").onclick=async()=>{const guess=Number(prompt("Guess a number from 1 to 5"));if(!Number.isInteger(guess)||guess<1||guess>5)return;try{const d=await request("/games/guess",{method:"POST",body:JSON.stringify({guess})});alert(d.message+"\nDemo points: "+d.demoPoints);loadMe();}catch(e){alert(e.message);}};
