{};
// Part A: Numeric Enums
// Task 1: Default numbering
enum Direction{
    Up,
    Down,
    Left,
    Right
}

console.log(`1. ${Direction.Up} ${Direction.Down} ${Direction.Left} ${Direction.Right}`);


// Task 2: Setting your own numbers
enum Priority {
    Low = 1,
    Medium,
    High
}

enum HttpStatus {
    OK = 200,
    NotFound = 404,
    ServerError = 500
}

console.log(`2. ${Priority.Low} ${Priority.Medium} ${Priority.High} | ${HttpStatus.NotFound}`);


// Task 3: Reverse mapping
console.log(`3. ${Direction[2]}`);
console.log(`3. Saved value 3 means: ${Priority[3]}`);


// Task 4: Using a numeric enum in a function
function isUrgent(priority: Priority): boolean {
    if (priority >= Priority.High) {
        return true;
    }
    return false;
}

console.log(`4. ${isUrgent(Priority.Low)} ${isUrgent(Priority.High)}`);

// try {
//     isUrgent("High");
// } catch (error) {
//     console.error(`4. Caught an error: ${error}`);
// }
// returns Argument of type '"High"' is not assignable to parameter of type 'Priority'. isUrgent("High"); Found 1 error in enums-lab.ts:46

// Part B: String Enums
// Task 5: A string enum

enum OrderStatus {
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED"
}

let currentStatus: OrderStatus = OrderStatus.Pending;
currentStatus = OrderStatus.Shipped;
console.log(`5. ${currentStatus}`);

// try{
//     currentStatus = "SHIPPED";
//     console.log(`5. ${currentStatus}`);
// } catch (error) {
//     console.error(`5. Caught an error: ${error}`);
// }
// returns an error Type '"SHIPPED"' is not assignable to type 'OrderStatus'. currentStatus = "SHIPPED"; Found 1 error in enums-lab.ts

// Task 6: A switch over a string enum
function getMessage(s: OrderStatus): string {
    switch (s) {
        case OrderStatus.Pending: return "Your order is being processed.";
        case OrderStatus.Shipped: return "Your order is on the way.";
        case OrderStatus.Delivered: return "Your order has been delivered.";
    }
}

console.log(`6. ${getMessage(OrderStatus.Shipped)}`);

// Task 7: Listing the values
console.log(`7. ${Object.values(OrderStatus)}`);
console.log(`7. ${Object.keys(Direction)}`);
console.log(`7. ${Object.keys(Direction).filter(key => !Number.isNaN(Number(key)))}`);


// Task 8: Checking a plain string
function toOrderStatus(status: string): OrderStatus | undefined {
    switch (status) {
        case OrderStatus.Pending: return OrderStatus.Pending;
        case OrderStatus.Shipped: return OrderStatus.Shipped;
        case OrderStatus.Delivered: return OrderStatus.Delivered;
        default: return undefined;
    }
}

console.log(`8. ${toOrderStatus("DELIVERED")} ${toOrderStatus("LOST")}`);