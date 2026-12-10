function addition(a, b) {
    return a + b;
}

function subtraction(a, b) {
    return a - b;
}

function multiplication(a, b) {
    return a * b;
}

function division(a, b) {
    return a / b;
}

function calculate(a, b, operation) {
    return operation(a, b);
}

// Example usage of calculate function
console.log(`10 + 5 = ${calculate(10, 5, addition)}`);
console.log(`10 - 5 = ${calculate(10, 5, subtraction)}`);
console.log(`10 * 5 = ${calculate(10, 5, multiplication)}`);
console.log(`10 / 5 = ${calculate(10, 5, division)}`);