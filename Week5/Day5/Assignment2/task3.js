//Task 3: Read Nested JSON

const orderJSON = '{"orderId": 1042, "customer": {"name": "Ravi", "city": "Pune"}, \
  "items": [{"item": "Pen", "price": 20, "qty": 5}, \
            {"item": "Book", "price": 350, "qty": 2}, \
            {"item": "Bag", "price": 900, "qty": 1}]}';

const order = JSON.parse(orderJSON);
console.log(`Customer: ${order.customer.name} | City: ${order.customer.city}`);
order.items.map(item => `Item: ${item.item} x ${item.qty} = $ ${item.price * item.qty}`).forEach(txt => console.log(txt));
console.log(`Order Total: $ ${order.items.reduce((total, item) => total + item.price * item.qty, 0)}`);
order.status = "PLACED";
console.log(JSON.stringify(order, null, 2));

