// Task 4: Create a Promise - Check Stock

function checkStock(item, qty) {
    const stock = {
        pen: 10, book: 3, bag: 0 
    }
    return new Promise((resolve, reject) => {
        if (stock[item] >= qty) {
            resolve(`${qty} ${item}(s) available`);
        }
        else {
            reject(new Error(`Out of stock: ${item}`))
        }
    });
}

console.log("Checking stock...");
checkStock("pen", 5)
    .then(message => console.log(message))
    .catch(error => console.error(error))
    .finally(() => console.log("Stock check complete"));

checkStock("bag", 1)
    .then(message => console.log(message))
    .catch(error => console.error(error))
    .finally(() => console.log("Stock check complete"));

checkStock("book", 3)
    .then(message => console.log(message))
    .catch(error => console.error(error))
    .finally(() => console.log("Stock check complete"));

// Successful checks are returned first regardless of the order they were called in. This is because each 
// Promise resolves independently, and console.log and console.error output to different streams

