// Task 3: Read Nested JSON
const orderJSON = '{"orderId": 1042, "customer": {"name": "Ravi", "city": "Pune"}, ' +
  '"items": [{"item": "Pen", "price": 20, "qty": 5}, ' +
  '{"item": "Book", "price": 350, "qty": 2}, ' +
  '{"item": "Bag", "price": 900, "qty": 1}]}';

const order = JSON.parse(orderJSON);

// Customer details
console.log("Customer:", order.customer.name, "from", order.customer.city);

// Each item as "Pen × 5 = ₹100"
const lines = order.items.map(i => `${i.item} × ${i.qty} = ₹${i.price * i.qty}`);
lines.forEach(line => console.log(line));

// Order total using reduce()
const total = order.items.reduce((sum, i) => sum + i.price * i.qty, 0);
console.log("Order total: ₹" + total);

// Add a status and print formatted JSON (2-space indent)
order.status = "PLACED";
console.log(JSON.stringify(order, null, 2));
