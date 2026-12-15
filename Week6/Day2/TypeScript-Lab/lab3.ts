// Lab 3: Partial - Update Book Details
export {};

interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Create Partial utility type
type UpdateBook = Partial<Book>;

// Create original book object
let book: Book = {
    id: 1,
    title: "TypeScript Basics",
    author: "Ashu",
    price: 500
}

// Create update object
const updateBookDetails = (priceUpdate: UpdateBook): Book => {
    return { ...book, ...priceUpdate };
};

// Display updated details
let updatedBook = updateBookDetails({ price: 600 });
console.log(`Original Book Price: ${book.price}`);
console.log(`Updated Book Price: ${updatedBook.price}`);