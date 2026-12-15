// Lab 7 (Challenge): Library Inventory
export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string;
}

// Derived types: NewItem, ItemUpdate, ItemSummary, CatalogRecord
type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<LibraryItem>;

// Loan tuple type
type Loan = [itemID: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
let nextId = 1;

// addItem(), updateItem(), getField()
function addItem(newItem: NewItem): LibraryItem {
    const item: LibraryItem = { id: nextId++, ...newItem};
    inventory.push(item);
    return item;
}

function updateItem(id: number, changes: ItemUpdate): LibraryItem | undefined {
    const index = inventory.findIndex((item) => item.id === id);
    if (index === -1) {
        return undefined;
    }
    const currentItem = inventory[index]
    if (currentItem === undefined) {
        return undefined;
    }
    const updatedItem: LibraryItem = { ...currentItem, ...changes };
    inventory[index] = updatedItem;
    return updatedItem;
}

function getField<T extends keyof LibraryItem> (item: LibraryItem, key: T): LibraryItem[T] {
    return item[key];
}

function toSummary(item: LibraryItem): ItemSummary {
    return {title: item.title, author: item.author};
}

function toCatalogRecord(item: LibraryItem): CatalogRecord {
    return {...item, isbn: item.isbn ?? "NaN"};
}

// Add items and print inventory
addItem({ title: "Clean Code", author: "Robert C. Martin", copies: 3, isbn: "9780132350884" });
addItem({ title: "Refactoring", author: "Martin Fowler", copies: 2 });

function getInventory() {
    console.log("Inventory:");
    for (const item of inventory) {
        const summary = toSummary(item);
        console.log(`${item.id}. ${summary.title} by ${summary.author} (${item.copies} copies)`)
    }
}

getInventory();

// Update copies
const updated = updateItem(2, {copies: 5});
console.log();
console.log(`Updated copies of "${updated?.title}": ${updated?.copies}`);
console.log()


// Loans
const loans: Loan[] = [[1, "Amit", 14], [2, "Priya", 7], ];

// Print loans
console.log("Loans:");
for (const [itemId, borrower, days] of loans) {
    const title = inventory.find((i) => i.id === itemId)?.title;
    console.log(`${borrower} borrowed "${title}" for ${days} days`);
}

// Print a read-only catalog record
const currentItem = inventory[1]
if (currentItem !== undefined) {
    const record = toCatalogRecord(currentItem);
    console.log();
    console.log(`Catalog Record: ${record.id} | ${record.title} | ISBN: ${record.isbn}`);
    // Error: Cannot assign to 'copies' because it is a read-only property
    // record.copies = 10;
}

