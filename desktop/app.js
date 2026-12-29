const API="https://enmzowojwvxqaqhqcbkl.supabase.co",KEY="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVubXpvd29qd3Z4cWFxaHFjYmtsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzAzMTcwODUsImV4cCI6MjA4NTg5MzA4NX0._mufqy2L6Heti74oE6xxmPF3hbBeYBDXMYMLZwVWtlA";
let token,user,tech;
const $=(tag,text,click)=>{const e=document.createElement(tag);if(text)e.textContent=text;if(click)e.onclick=click;return document.body.appendChild(e)};
const field=(hint,type="text")=>{const e=$("input");e.placeholder=hint;e.type=type;return e};
const pick=(label,items,value)=>{$("label",label);const s=$("select");items.forEach(i=>s.add(new Option(i||"-",i)));s.value=value||"";return s};
const screen=t=>{document.body.replaceChildren();$("h1",t)};
async function call(path,body,method=body?"POST":"GET"){
  const r=await fetch(API+path,{method,headers:{apikey:KEY,Authorization:"Bearer "+(token||KEY),"Content-Type":"application/json"},body:body&&JSON.stringify(body)});
  const t=await r.text(); if(!r.ok)throw new Error(t); return t?JSON.parse(t):null;
}
onunhandledrejection=e=>alert(e.reason.message);
const me=()=>({tech_email:tech.email,tech_uuid:tech.uuid});
const TECH=KIND==="technician";
function login(){
  screen(TECH?"Technician login":"Log in");
  const a=field("Email","email"),b=field(TECH?"Technician UUID":"Password","password");
  $("button","Log in",async()=>{
    if(TECH){tech={email:a.value.trim(),uuid:b.value.trim()};const r=await call("/rest/v1/rpc/technician_authenticate",me());if(!r)return alert("Wrong email or UUID");tech.name=r.full_name}
    else{const r=await call("/auth/v1/token?grant_type=password",{email:a.value.trim(),password:b.value});token=r.access_token;user=r.user}
    list();
  });
}
async function list(){
  const rows=TECH?await call("/rest/v1/rpc/get_technician_service_requests",me()):await call("/rest/v1/service_requests?select=*&order=request_date.desc");
  screen(TECH?"Requests":"My requests");
  const open=rows.filter(o=>!["Delivered","Cancelled","No Show"].includes(o.status)).length;
  $("p",open+" not delivered");
  $("button","Refresh",list); if(!TECH)$("button","New request",create); $("button","Log out",()=>{token=user=tech=null;login()});
  const q=field("Search"),box=$("div");
  const draw=()=>{box.replaceChildren();rows.filter(o=>JSON.stringify(o).toLowerCase().includes(q.value.toLowerCase())).forEach(o=>{
    const c=$("div",[o.ticket_number+"  •  "+o.status,o.client_name,o.problem_description].filter(Boolean).join("\n"),()=>detail(o));c.className="t";box.append(c)})};
  q.oninput=draw;draw();
}
function detail(o){
  screen(o.ticket_number);$("button","Back",list);
  const info=$("div",[o.client_name,o.client_phone,o.client_email,o.problem_description,o.customer_notes,"Status: "+o.status,"Price: "+(o.final_price_tnd??"not set")+" TND","Notes: "+(o.technician_notes||"-")].filter(Boolean).join("\n"));info.className="t";
  if(!TECH)return;
  $("button","Assign to me",async()=>{await call("/rest/v1/rpc/technician_assign_to_me",{...me(),p_request_id:o.id});alert("Assigned to you")});
  const s=pick("Status",["New","In Diagnosis","Waiting Parts","In Repair","Testing","Ready","Delivered","Cancelled","No Show"],o.status);
  const p=pick("Priority",["Low","Normal","High","Urgent"],o.priority);
  const w=pick("Technician status",["","Accepted","Working","Waiting Approval","Blocked","Completed"],o.technician_status);
  const m=pick("Payment method",["","Cash","Card","Flouci","PayPal","Bank Transfer","Other"],o.payment_method);
  const price=field("Final price (TND)","number"),paid=field("Paid (TND)","number"),notes=$("textarea");
  price.value=o.final_price_tnd??"";paid.value=o.paid_tnd??"";notes.value=o.technician_notes||"";notes.placeholder="Technician notes";
  $("button","Save",async()=>{
    const b={...me(),p_request_id:o.id,p_status:s.value,p_priority:p.value,p_technician_status:w.value,p_payment_method:m.value,p_technician_notes:notes.value};
    if(price.value)b.p_final_price_tnd=+price.value; if(paid.value)b.p_paid_tnd=+paid.value;
    const now=new Date().toISOString();
    if(["Ready","Delivered"].includes(s.value)&&!o.completed_at)b.p_completed_at=now;
    if(s.value==="Delivered"&&!o.delivered_at)b.p_delivered_at=now;
    const r=await call("/rest/v1/rpc/technician_update_request",b); if(!r?.ok)return alert("Not saved"); list();
  });
}
function create(){
  screen("New request");$("button","Back",list);
  const device=pick("Device type",["Desktop","Laptop","All-in-One","Phone","Tablet","Server","Other"],"Laptop");
  const name=field("Full name"),phone=field("Phone number"),problem=$("textarea");problem.placeholder="Describe the problem";
  $("button","Send request",async()=>{
    if(!name.value||!phone.value||!problem.value)return alert("Fill in all fields");
    const r=await fetch(API+"/rest/v1/service_requests",{method:"POST",headers:{apikey:KEY,Authorization:"Bearer "+token,"Content-Type":"application/json"},
      body:JSON.stringify({client_id:user.id,client_phone:phone.value,problem_description:problem.value,priority:"Normal",customer_notes:"--- Device ---\nDevice: "+device.value+"\n--- Contact ---\nName: "+name.value+"\nPhone: "+phone.value})});
    if(!r.ok)throw new Error(await r.text()); list();
  });
}
login();