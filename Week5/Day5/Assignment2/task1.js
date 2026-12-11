// Task 1: JSON Round Trip

let product = {
    ProductID : 1,
    ProductName : "Laptop",
    ProductPrice: 999.99,
    inStock: true,
    tags: ["electronics", "computers"],
    // generates the created date for the product to be current time of execution it will be included in the JSON string as a plain string
    createdOn: new Date(),
    // discount is initially undefined which is not a JSON value and will be omitted in the JSON string
    discount: undefined,
    // getLabel is a method that returns the product name and will be omitted in the JSON string as well
    getLabel() {
        return this.ProductName;
    }
}

let jsonString = JSON.stringify(product);
console.log(jsonString);
let parsedProduct = JSON.parse(jsonString);
console.log(parsedProduct);

console.log(product.getLabel());

