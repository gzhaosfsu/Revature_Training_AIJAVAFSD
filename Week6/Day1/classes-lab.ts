// Task 1: A basic class

class Book {
    title: string;
    author: string;

    constructor(title: string, author: string) {
        this.title = title;
        this.author = author;
    }

    getInfo(): string {
        return `1. ${this.title} by ${this.author}`;
    }
}

let book = new Book("TypeScript Basics", "Ashu");
console.log(book.getInfo());

// Task 2: Access modifiers and readonly
class LibraryMember {
    readonly memberID: string = "M-";
    private borrowedCount: number = 0;

    constructor(memberID: string){
        this.memberID = this.memberID + memberID;
    }

    borrow() {
        if (this.borrowedCount >= 3) {
            console.log("2. Limit reached: you can borrow only 3 books")
        }
        else {
            this.borrowedCount++;
        }
    }

    getBorrowedCount(): number {
        return this.borrowedCount;
    }
}

let member = new LibraryMember("101");
member.borrow();
member.borrow();
member.borrow();
member.borrow();
console.log(`2. ${member.memberID} has borrowed ${member.getBorrowedCount()}`)


// Task 3: Parameter properties

class Laptop {
    public brand: string;
    private price: number;

    constructor(brand: string, price: number) {
        this.brand = brand;
        this.price = price;
    }

    priceAfterDiscount(percent: number) : number {
        return this.price * (1 - percent/100);
    }
}

const laptop = new Laptop("Dell", 50000);
console.log(`3. ${laptop.brand} after 10% discount: ${laptop.priceAfterDiscount(10)}`);

// Task 4: Getters and Setters
class Result {
    private _score: number = 0;

    set score(value: number) {
        if (value <= 0 || value > 100) {
            console.log(`4. Invalid score: ${value}`);
        }
        else {
            this._score = value;
        }
    }

    get grade(): string {
        if (this._score < 50) {
            return "F";
        }
        else if (this._score < 75) {
            return "C";
        }
        else if (this._score < 90) {
            return "B";
        }
        else {
            return "A";
        }
    }
}

const result = new Result();
result.score = 120;
result.score = 82;
console.log(`4. Grade: ${result.grade}`);

class IdGenerator {
    static nextId: number = 1;

    static generate(): string {
        return `EMP-${this.nextId++}`;
    }
}

console.log(`5. ${IdGenerator.generate()} ${IdGenerator.generate()} ${IdGenerator.generate()}`);

// Task 6: Inheritance with extends and super
class Employee {
    name: string;
    salary: number;

    constructor(name: string, salary: number) {
        this.name = name;
        this.salary = salary;
    }

    describe(): string {
        return (`${this.name} earns ₹${this.salary}`);
    }
}

class Manager extends Employee {
    teamSize: number;

    constructor(name:string, salary: number, teamSize: number){
        super(name, salary);
        this.teamSize = teamSize;
    }

    describe(): string {
        return (`${super.describe()} and manages ${this.teamSize} people`);
    }
}

const employee1 = new Employee("Ravi", 40000);
const employee2 = new Manager("Meera", 90000, 5);
console.log(employee1.describe());
console.log(employee2.describe());

// Task 7: Abstract classes
abstract class Vehicle {
    name: string;

    constructor(name: string) {
        this.name = name;
    }

    abstract wheels(): number;

    info(): string {
        return `7. ${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    wheels(): number {
        return 4;
    }

    constructor(name: string) {
        super(name);
    }
}

class Bike extends Vehicle {
    wheels() {
        return 2;
    }
    constructor(name: string) {
        super(name);
    }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
vehicles.forEach(vehicle => console.log(vehicle.info()));
//new Vehicle("test") // does not compile as cannot create an instance of an abstract class


// Task 8: Implementing an interface
interface Payable {
    pay(amount: number): string;
}

class UpiPayment implements Payable{
    UPIid: string;

    constructor(UPIid: string) {
        this.UPIid = UPIid;
    }

    pay(amount: number): string {
        return `8. Paid ₹${amount} using UPI (${this.UPIid})`
    }
}

class CardPayment implements Payable{
    lastFour: number;

    constructor(lastFour: number) {
        this.lastFour = lastFour;
    }

    pay(amount: number): string {
        return `8. Paid ₹${amount} using card ending ${this.lastFour}`
    }
}

const payments: Payable[] = [new UpiPayment("asha@okbank"), new CardPayment(4321)];
payments.forEach(payment => console.log(payment.pay(500)));
