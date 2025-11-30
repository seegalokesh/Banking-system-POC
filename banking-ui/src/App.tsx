import React, { useState } from 'react';
import axios from 'axios';

export default function App(){
  const [role, setRole] = useState<'ADMIN'|'CUST'|null>(null);
  const [card, setCard] = useState('4123456789012345');
  const [pin, setPin] = useState('1234');
  const [amount, setAmount] = useState(100);

  if (!role) {
    return <div style={{padding:20}}>
      <h2>Login (POC)</h2>
      <button onClick={()=>setRole('CUST')}>Customer</button>
      <button onClick={()=>setRole('ADMIN')}>Super Admin</button>
    </div>
  }

  if (role==='ADMIN') {
    return <Admin onBack={()=>setRole(null)} />;
  }
  return <Customer card={card} pin={pin} amount={amount} setCard={setCard} setPin={setPin} setAmount={setAmount} onBack={()=>setRole(null)} />;
}

function Customer({card,pin,amount,setCard,setPin,setAmount,onBack}:any){
  const [balance, setBalance] = useState<number|null>(null);
  const [logs, setLogs] = useState<any[]>([]);

  async function fetchBalance(){
    const res = await axios.post('http://localhost:8081/transaction', { cardNumber: card, pin, amount:0, type:'topup' }).catch(()=>null);
    if (res && res.data && res.data.status==='SUCCESS') {
      const tx = await axios.get('http://localhost:8082/transactions/'+card);
      setLogs(tx.data);
      const balResp = await axios.get('http://localhost:8082/card/'+card).catch(()=>null);
      if (balResp && balResp.data && balResp.data.balance!==undefined) setBalance(balResp.data.balance);
    } else {
      alert('PIN invalid or system unreachable');
    }
  }

  async function doTopup(){
    const res = await axios.post('http://localhost:8081/transaction', { cardNumber: card, pin, amount:Number(amount), type:'topup' });
    alert(JSON.stringify(res.data));
    fetchBalance();
  }

  return <div style={{padding:20}}>
    <h3>Customer Dashboard</h3>
    <div><button onClick={onBack}>Logout</button></div>
    <div>
      <label>Card: <input value={card} onChange={e=>setCard(e.target.value)} /></label>
      <label> PIN: <input value={pin} onChange={e=>setPin(e.target.value)} /></label>
    </div>
    <div>
      <button onClick={fetchBalance}>Refresh</button>
    </div>
    <div>
      <h4>Balance: {balance===null? '—' : balance}</h4>
      <div>
        <input type="number" value={amount} onChange={e=>setAmount(Number(e.target.value))} /> <button onClick={doTopup}>Top-up</button>
      </div>
    </div>
    <div>
      <h4>Transactions</h4>
      <pre>{JSON.stringify(logs,null,2)}</pre>
    </div>
  </div>
}

function Admin({onBack}:any){
  const [logs, setLogs] = useState<any[]>([]);
  async function refresh(){
    const r = await axios.get('http://localhost:8082/transactions');
    setLogs(r.data);
  }
  return <div style={{padding:20}}>
    <h3>Admin Dashboard</h3>
    <button onClick={onBack}>Logout</button>
    <button onClick={refresh}>Refresh</button>
    <pre>{JSON.stringify(logs,null,2)}</pre>
  </div>
}
