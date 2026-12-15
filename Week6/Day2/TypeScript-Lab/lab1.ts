// Lab 1: Tuple - Student Information
export {};

// Declare a tuple
let student: [number, string, number] = [101, "Amit", 85];

// Display student details
console.log(`Student ID: ${student[0]}`);
console.log(`Student Name: ${student[1]}`);
console.log(`Student Marks: ${student[2]}`);

// Use destructuring
const [id, name, marks] = student;
console.log(`Student Name in Uppercase: ${name.toUpperCase()}`);

// Error: Type 'string' is not assignable to type 'number' & Type 'number' is not assignable to type 'string'
// The ordering of elements is important in a tuple as the compliler expects the declared types in the order of declaration.
// student  = ["Amit", 101, 85]; 