// Lab 4: Pick and Omit - Customer Information
export {};

interface Customer {
    id: number;
    name: string;
    email: string;
    password: string;
}

// Use Pick
type pickedCustomer = Pick<Customer, "name" | "email">;

// Use Omit
type omittedCustomer = Omit<Customer, "password">;

// Create objects
let customer: Customer = {
    id: 101,
    name: "Priya",
    email: "pria@gmail.com",
    password: "secret"
};

let CustomerContact: pickedCustomer = {
    name: customer.name,
    email: customer.email
};

let publicCustomer: omittedCustomer = {
    id: customer.id,
    name: customer.name,
    email: customer.email
    // Error: Property 'password' does not exist on type 'omittedCustomer'.
    // password: customer.password 
};

// Display details
console.log("Customer Contact Information:");
console.log(`Name: ${CustomerContact.name}`);
console.log(`Email: ${CustomerContact.email}`);

console.log();

console.log("Customer Public Information:")
console.log(`ID: ${publicCustomer.id}`);
console.log(`Name: ${publicCustomer.name}`);
console.log(`Email: ${publicCustomer.email}`);