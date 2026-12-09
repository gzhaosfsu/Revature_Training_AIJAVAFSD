// Task 1: Calcculate Simple Interest
// Formula: SI = (P * R * T) / 100

function calculateSimpleInterest(principal, rate, time) {
    let simpleInterest = (principal * rate * time) / 100;
    console.log(`Principal: ${principal}, Rate: ${rate}, Time: ${time}`);
    console.log(`Simple Interest: ${simpleInterest}`);
    console.log(`Total Amount: ${principal + simpleInterest}`)
}

console.log(`--- Simple Interest Calculator ---`);
calculateSimpleInterest(1000, 5, 2);

// Task 2: Even or Odd
function checkEvenOrOdd(number) {
    switch(true) {
        case number % 2 === 0:
            console.log(`${number} is even`);
            break;
        default:
            console.log(`${number} is odd`);
    }
}

console.log(`--- Even or Odd ---`);
checkEvenOrOdd(4);
checkEvenOrOdd(7);

// Task 3: Largest of three numbers
function findLargestofThree(a, b, c) {
    let largest;
    if(a >= b && a >= c) {
        largest = a;
    } else if(b >= a && b >= c) {
        largest = b;
    } else {
        largest = c;
    }
    console.log(`Largest of ${a}, ${b}, and ${c} is ${largest}`);
}

console.log(`--- Largest of Three Numbers ---`);
findLargestofThree(10, 20, 15);

// Task 4: Grade Calculator
function calculateGrade(marks)  {
    if (marks >= 90) {
        console.log(`${marks}: A`);
    } else if (marks >= 75 && marks < 90) {
        console.log(`${marks}: B`);
    } else if (marks >= 50 && marks < 75) {
        console.log(`${marks}: C`);
    } else {
        console.log(`${marks}: Fail`);
    }
}

console.log(`--- Grade Calculator ---`);
calculateGrade(95);
calculateGrade(80);
calculateGrade(60);
calculateGrade(40);


// Task 5: Factorial Calculator
function calculateFactorial(n) {
    if (n < 0) {
        console.log(`Factorial cannot be calculated for negative numbers`);
        return;
    }
    let factorial = 1;
    for (let i = 1; i <= n; i++) {
        factorial *= i;
    }
    console.log(`Factorial of ${n} is ${factorial}`);
}

console.log(`--- Factorial Calculator ---`);
calculateFactorial(10);
calculateFactorial(5);
calculateFactorial(0);
calculateFactorial(-3);


// Task 6: Reverse a String
function reverseString(str) {
    let reversed = '';
    for (let i = str.length - 1; i >= 0; i--) {
        reversed += str[i];
    }
    console.log(`Original String: ${str}`);
    console.log(`Reversed String: ${reversed}`);
}

console.log(`--- Reverse String ---`);
reverseString("hello");
reverseString("JavaScript");


// Task 7: Array Operations
function arrayOperations(array) {
    console.log(`Array elements: ${array}`);
    let sum = 0;
    for (let i = 0; i < array.length; i++) {
        sum += array[i]
    }
    console.log(`Sum of array elements: ${sum}`);
    let largest = 0;
    for (let i = 0; i < array.length; i++) {
        if (array[i] > largest) {
            largest = array[i];
        }
    }
    console.log(`Largest of array elements: ${largest}`);

    let evenArray = [];
    array.filter(num => num % 2 === 0).forEach(num => evenArray.push(num));
    console.log(`Even array elements: ${evenArray}`);
}

console.log(`--- Array Operations ---`);
arrayOperations([1, 2, 3, 4, 5, 6]);
arrayOperations([10, 15, 20, 25, 30]);
arrayOperations([7, 14, 21, 28, 35]);


// Task 8: Count Vowels
function countVowels(str) {
    let vowelsCount = 0;
    const vowels = ['a', 'e', 'i', 'o', 'u'];
    for (let i = 0; i < str.length; i++) {
        if (vowels.includes(str[i].toLowerCase())) {
            vowelsCount++;
        }
    }
    console.log(`Number of vowels in "${str}": ${vowelsCount}`);
}

console.log(`--- Count Vowels ---`);
countVowels("hello");
countVowels("JavaScript");


// Task 9: Student Object

const student = {
    name: "Garvin Zhao",
    rollNo: 123,
    marks: [85, 70, 90],

    getAverage: function() {
        const sum = this.marks.reduce((total, mark) => total + mark, 0);
        return sum/this.marks.length;
    }
};

console.log(`--- Student Object ---`);
console.log(`Student Name: ${student.name}`);
console.log(`Roll No: ${student.rollNo}`);
console.log(`Marks: ${student.marks}`);
console.log(`Average Marks: ${student.getAverage()}`);

// Task 10: Employee and PermanentEmployee - implement Inheritance

class Employee {
    name;
    id;
    salary;
    constructor(name, id, salary) {
        this.name = name;
        this.id = id;
        this.salary = salary;
    }

    displayDetails() {
        console.log(`Name: ${this.name}`);
        console.log(`ID: ${this.id}`);
        console.log(`Salary: ${this.salary}`);
    }
}

class PermanentEmployee extends Employee {
    constructor(name, id, salary, bonus) {
        super(name, id, salary);
        this.bonus = bonus;
    }

    displayDetails() {
        super.displayDetails();
        console.log(`Bonus: ${this.bonus}`);
    }
}

console.log(`--- Employee and PermanentEmployee ---`);
const emp1 = new Employee("Alice", 101, 50000);
const permEmp1 = new PermanentEmployee("Bob", 102, 60000, 5000);

emp1.displayDetails();
permEmp1.displayDetails();
