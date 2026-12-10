function addition(a, b) {
    console.log("Addition called");
    return a + b;
}

function subtraction(a, b) {
    console.log("Subtraction called");
    return a - b;
}

function multiplication(a, b) {
    console.log("Multiplication called");
    return a * b;
}

function division(a, b) {
    console.log("Division called");
    return a / b;
}

function calculate(a, b, operation) {
    let result = operation(a, b);
    console.log(`Result: ${result}`);
}

// Example usage of calculate function
calculate(10, 5, addition);
calculate(10, 5, subtraction);
calculate(10, 5, multiplication);
calculate(10, 5, division);
