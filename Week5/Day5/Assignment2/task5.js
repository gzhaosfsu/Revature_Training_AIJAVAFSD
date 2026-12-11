// Task 5: Promise Chaining - Checkout Flow

function login(username) {
    return new Promise((resolve, reject) => {
        setTimeout(() => {
            if (username != null && username.length > 0) {
                resolve(`user.id: 1, user.name: ${username}`);
            }
            else {
                reject(new Error("Username cannot be empty"));
            }
         }, 500);
    });
}

function getCart(user) {
    return new Promise((resolve, reject) => {
        setTimeout(() => {
            resolve([ "Item 1", "Item 2", "Item 3" ]);
        }, 500);
    });
}

function placeOrder(cart) {
    return new Promise((resolve, reject) => {
        setTimeout(() => {
            resolve(`${cart.length} items ordered with total price $$${Math.round(Math.random() * 100)}`);
        }, 500);
    });
}

let cart = {
    items: ["Item 1", "Item 2", "Item 3"]
}
login("John")
    .then(user => getCart(user))
    .then(cart => placeOrder(cart))
    .then(orderConfirmation => console.log(orderConfirmation))
    .catch(error => console.error(error));


login("")
    .then(user => getCart(user))
    .then(cart => placeOrder(cart))
    .then(orderConfirmation => console.log(orderConfirmation))
    .catch(error => console.error(error));
