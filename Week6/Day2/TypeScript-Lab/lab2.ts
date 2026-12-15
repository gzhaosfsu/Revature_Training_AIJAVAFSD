// Lab 2: keyof - Product Property Access
export {};

interface Product {
    id: number;
    name: string;
    price: number;
    category: string;
}

// Create ProductKeys using keyof
type ProductKeys = keyof Product;
let key1 : ProductKeys = "id";
let key2 : ProductKeys = "name";
let key3 : ProductKeys = "price";
let key4 : ProductKeys = "category";

// Create product object
let product: Product = {
    id: 1,
    name: "Laptop",
    price: 55000,
    category: "Electronics"
}

// Create displayProductProperty function
function displayProductProperty(key: keyof Product): string {
    return product[key].toString();
}

// Call the function
console.log(`Product Property: ${key2}`);
console.log(`Value: ${displayProductProperty(key2)}`);

console.log();

console.log(`Product Property: ${key3}`);
console.log(`Value: ${displayProductProperty(key3)}`);