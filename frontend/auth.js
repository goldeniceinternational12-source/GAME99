const $=id=>document.getElementById(id);
const API="http://localhost:8080/api";
let method="phone";
document.querySelectorAll("[data-tab]").forEach(b=>b.onclick=()=>{
 method=b.dataset.tab;
 document.querySelectorAll("[data-tab]").forEach(x=>x.classList.toggle("active",x===b));
 $("phoneGroup").classList.toggle("hidden",method!=="phone");
 $("emailGroup").classList.toggle("hidden",method!=="email");
});
if($("toggle")) $("toggle").onclick=()=>{const p=$("password");p.type=p.type==="password"?"text":"password";$("toggle").textContent=p.type==="password"?"Show":"Hide";};
async function api(path,body){const r=await fetch(API+path,{method:"POST",headers:{"Content-Type":"application/json"},credentials:"include",body:JSON.stringify(body)});const data=await r.json().catch(()=>({message:"Unexpected server response"}));if(!r.ok)throw Error(data.message||"Request failed");return data;}
if($("loginForm")) $("loginForm").onsubmit=async e=>{
 e.preventDefault();$("message").textContent="";
 try{await api("/auth/login",{identifier:method==="phone"?$("phone").value.trim():$("email").value.trim(),password:$("password").value});location.href="home.html";}
 catch(err){$("message").textContent=err.message;}
};
if($("registerForm")) $("registerForm").onsubmit=async e=>{
 e.preventDefault();$("message").textContent="";
 if($("password").value!==$("confirm").value){$("message").textContent="Passwords do not match.";return;}
 try{await api("/auth/register",{name:$("name").value.trim(),email:$("email").value.trim(),password:$("password").value});location.href="home.html";}
 catch(err){$("message").textContent=err.message;}
};
if($("forgot")) $("forgot").onclick=e=>{e.preventDefault();$("message").textContent="Contact support to request a password reset. Self-service recovery is not enabled yet.";};
if($("register")) $("register").onclick=e=>{e.preventDefault();location.href="register.html";};
