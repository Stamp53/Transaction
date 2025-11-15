const resultEl = document.getElementById('result');
const RAZORPAY_KEY = 'rzp_test_1DP5MMOkX3G8zV';

function showResult(obj) {
  if (typeof obj === 'string') resultEl.textContent = obj;
  else resultEl.textContent = JSON.stringify(obj, null, 2);
}

async function postJson(url, data) {
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`${res.status} ${res.statusText}: ${text}`);
  }
  return res.json().catch(() => null);
}

document.getElementById('paymentForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const form = e.target;

  const amount = parseFloat(form.amount.value);
  if (amount < 1) {
    showResult('Amount must be at least 1');
    return;
  }

  const customerName = form.customerName.value.trim();
  const customerEmail = form.customerEmail.value.trim();
  const currency = form.currency.value.trim();
  const description = form.description.value.trim();

  try {
    const options = {
      key: RAZORPAY_KEY,
      amount: Math.round(amount * 100),
      currency: currency,
      name: 'Payment Demo',
      description: description || 'Test Payment',
      prefill: {
        name: customerName,
        email: customerEmail
      },
      handler: async function (response) {
        try {
          await postJson('/api/transactions/verify?orderId=' + response.razorpay_order_id + '&paymentId=' + response.razorpay_payment_id + '&signature=' + response.razorpay_signature, {});
          showResult('Payment verified and saved successfully!');
        } catch (err) {
          showResult('Payment captured but verification failed: ' + err.message);
        }
      },
      modal: {
        ondismiss: function() {
          showResult('Payment cancelled by user');
        }
      }
    };

    const rzp = new Razorpay(options);
    rzp.open();
  } catch (err) {
    showResult('Error: ' + err.message);
  }
});

document.getElementById('saveForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const form = e.target;

  const amount = parseFloat(form.amount.value);
  if (amount < 0) {
    showResult('Amount cannot be negative');
    return;
  }

  const data = {
    razorpayPaymentId: form.razorpayPaymentId.value.trim(),
    razorpayOrderId: form.razorpayOrderId.value.trim(),
    amount: amount,
    currency: form.currency.value.trim(),
    status: form.status.value.trim(),
    customerEmail: form.customerEmail.value.trim(),
    customerName: form.customerName.value.trim(),
    description: form.description.value.trim(),
    createdAt: Date.now()
  };
  try {
    const saved = await postJson('/api/transactions/save', data);
    showResult(saved || 'Saved (no body returned)');
    form.reset();
  } catch (err) {
    showResult(err.message);
  }
});

document.getElementById('verifyForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const form = e.target;
  const params = new URLSearchParams({
    orderId: form.orderId.value.trim(),
    paymentId: form.paymentId.value.trim(),
    signature: form.signature.value.trim()
  });
  try {
    const res = await fetch('/api/transactions/verify?' + params.toString(), {
      method: 'POST'
    });
    const text = await res.text();
    if (!res.ok) throw new Error(`${res.status} ${text}`);
    showResult(text);
    form.reset();
  } catch (err) {
    showResult(err.message);
  }
});

document.getElementById('getForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const id = document.getElementById('lookupPaymentId').value.trim();
  if (!id) return showResult('Enter a paymentId');
  try {
    const res = await fetch('/api/transactions/' + encodeURIComponent(id));
    if (res.ok) {
      const json = await res.json();
      showResult(json);
    } else {
      const text = await res.text();
      throw new Error(`${res.status} ${text}`);
    }
  } catch (err) {
    showResult(err.message);
  }
});
