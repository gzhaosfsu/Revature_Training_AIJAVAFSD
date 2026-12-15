// Lab 5: Required and Readonly - Vehicle Registration
export {};

interface Vehicle {
    id?: number;
    brand?: string;
    model?: string;
}

// Use Required
type registeredVehicle = Required<Vehicle>;

// Use Readonly
type readonlyVehicle = Readonly<registeredVehicle>;

// Create vehicle object
let vehicle: readonlyVehicle = {
    id: 101,
    brand: "Toyota",
    // excluding model property at definition results in the following error:
    // error TS2741: Property 'model' is missing in type '{ id: number; brand: string; }' but required in type 'Readonly<Required<Vehicle>>
    // since readonlyVehicle type is a combination of Required and Readonly utility types, all properties are required and cannot be modified after initialization.
    model: "Innova"
};

// Display vehicle details
console.log(`Vehicle ID: ${vehicle.id}`);
console.log(`Vehicle Brand: ${vehicle.brand}`);
console.log(`Vehicle Model: ${vehicle.model}`);


// Try modifying vehicle brand
// error TS2540: Cannot assign to 'brand' because it is a read-only property.
// vehicle.brand = "Honda";