import React,{useState,useEffect} from 'react';
const API='http://localhost:8080/api';
async function request(path,method='GET',body=null,token=''){
 const res=await fetch(API+path,{method,headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},...(body?{body:JSON.stringify(body)}:{})});
 const data=await res.json().catch(()=>({}));
 if(!res.ok)throw Error(data.message||data.error||`HTTP ${res.status}`);
 return data;
}
export default function App(){
 const [auth,setAuth]=useState(()=>JSON.parse(sessionStorage.getItem('los_auth')||'null'));
 const [mode,setMode]=useState('login'),[form,setForm]=useState({name:'',email:'',password:''});
 const [loan,setLoan]=useState({loanType:'PERSONAL',amount:'50000',monthlyIncome:'30000',tenureMonths:'12'});
 const [items,setItems]=useState([]),[stats,setStats]=useState(null),[schedule,setSchedule]=useState(null),[error,setError]=useState(''),[info,setInfo]=useState('');
 const staff=auth&&auth.role!=='CUSTOMER';
 async function refresh(){
  if(!auth)return;
  try{
   setItems(await request(staff?'/loans':'/loans/my','GET',null,auth.token));
   if(staff)setStats(await request('/admin/dashboard','GET',null,auth.token));
  }catch(e){setError(e.message)}
 }
 useEffect(()=>{refresh()},[auth]);
 function notify(fn){setError('');setInfo('');return Promise.resolve().then(fn).catch(e=>setError(e.message))}
 async function login(e){
  e.preventDefault();
  notify(async()=>{const a=await request('/auth/'+mode,'POST',form);sessionStorage.setItem('los_auth',JSON.stringify(a));setAuth(a);setInfo('Signed in')});
 }
 async function apply(e){
  e.preventDefault();notify(async()=>{
   await request('/loans','POST',{...loan,amount:Number(loan.amount),monthlyIncome:Number(loan.monthlyIncome),tenureMonths:Number(loan.tenureMonths)},auth.token);
   setInfo('Application submitted');refresh();
  });
 }
 async function decide(id,approved){
  const reason=approved?'Approved after review':window.prompt('Reason for rejection:');
  if(!approved&&!reason)return;
  notify(async()=>{await request(`/loans/${id}/decision`,'PATCH',{approved,reason},auth.token);setInfo('Decision saved');refresh()});
 }
 async function showSchedule(id){notify(async()=>setSchedule({id,rows:await request(`/loans/${id}/schedule`,'GET',null,auth.token)}))}
 function logout(){sessionStorage.removeItem('los_auth');setAuth(null);setItems([]);setStats(null);setSchedule(null)}
 return <div className="app">
  <header><div><span className="logo">◆</span> <strong>LoanFlow</strong> <small>Origination System</small></div>{auth&&<div>Hi, {auth.name} <span className="tag">{auth.role}</span> <button className="ghost" onClick={logout}>Log out</button></div>}</header>
  <main>
   {error&&<div className="alert error">{error}</div>}{info&&<div className="alert ok">{info}</div>}
   {!auth?<section className="auth card"><h1>{mode==='login'?'Welcome back':'Create your account'}</h1><p>Manage loan applications securely.</p><form onSubmit={login}>
    {mode==='register'&&<label>Full name<input required placeholder="Your name" value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label>}
    <label>Email<input type="email" required placeholder="you@example.com" value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/></label>
    <label>Password<input type="password" minLength={mode==='register'?8:1} required value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/></label>
    <button className="primary">{mode==='login'?'Sign in':'Register'}</button></form>
    <button className="link" onClick={()=>setMode(mode==='login'?'register':'login')}>{mode==='login'?'Create a customer account':'Already registered? Sign in'}</button>
   </section>:<>
    <div className="heading"><div><h1>{staff?'Loan Operations Dashboard':'My Loan Dashboard'}</h1><p>{staff?'Review and manage incoming applications':'Apply for loans and track your application status'}</p></div></div>
    {staff&&stats&&<div className="stats">{Object.entries(stats).map(([k,v])=><div className="card stat" key={k}><span>{k}</span><strong>{v}</strong></div>)}</div>}
    {!staff&&<section className="card"><h2>New loan application</h2><form className="loanform" onSubmit={apply}>
     <label>Loan type<select value={loan.loanType} onChange={e=>setLoan({...loan,loanType:e.target.value})}><option>PERSONAL</option><option>HOME</option><option>VEHICLE</option></select></label>
     <label>Amount (₹)<input type="number" min="1000" required value={loan.amount} onChange={e=>setLoan({...loan,amount:e.target.value})}/></label>
     <label>Monthly income (₹)<input type="number" min="1" required value={loan.monthlyIncome} onChange={e=>setLoan({...loan,monthlyIncome:e.target.value})}/></label>
     <label>Tenure (months)<input type="number" min="1" max="360" required value={loan.tenureMonths} onChange={e=>setLoan({...loan,tenureMonths:e.target.value})}/></label>
     <button className="primary">Submit application</button>
    </form><p className="hint">Demo fixed interest rate: 10.50% annually. Officer approval is manual.</p></section>}
    <section className="card"><div className="tablehead"><h2>{staff?'All applications':'My applications'}</h2><button className="ghost" onClick={refresh}>Refresh</button></div>
     <div className="tablewrap"><table><thead><tr><th>ID</th><th>Customer</th><th>Type</th><th>Amount</th><th>Tenure</th><th>Status</th><th>Actions</th></tr></thead><tbody>
      {items.map(l=><tr key={l.id}><td>#{l.id}</td><td>{l.customerName}</td><td>{l.loanType}</td><td>₹{Number(l.amount).toLocaleString('en-IN')}</td><td>{l.tenureMonths} mo</td><td><span className={'status '+l.status.toLowerCase()}>{l.status}</span></td><td className="actions">
       {staff&&l.status==='PENDING'&&<><button onClick={()=>decide(l.id,true)}>Approve</button><button className="danger" onClick={()=>decide(l.id,false)}>Reject</button></>}
       {l.status==='APPROVED'&&<button onClick={()=>showSchedule(l.id)}>EMI schedule</button>}
       {l.status==='REJECTED'&&<span title={l.decisionReason||''}>{l.decisionReason||'Rejected'}</span>}
      </td></tr>)}
      {!items.length&&<tr><td colSpan="7">No applications found.</td></tr>}
     </tbody></table></div>
    </section>
    {schedule&&<section className="card"><div className="tablehead"><h2>Repayment schedule · Loan #{schedule.id}</h2><button onClick={()=>setSchedule(null)}>Close</button></div><div className="tablewrap"><table><thead><tr><th>Month</th><th>EMI</th><th>Principal</th><th>Interest</th><th>Balance</th></tr></thead><tbody>{schedule.rows.map(r=><tr key={r.month}><td>{r.month}</td>{['payment','principal','interest','balance'].map(k=><td key={k}>₹{Number(r[k]).toLocaleString('en-IN')}</td>)}</tr>)}</tbody></table></div></section>}
   </>}
  </main><footer>LoanFlow · Educational demo · No real banking transactions</footer>
 </div>
}