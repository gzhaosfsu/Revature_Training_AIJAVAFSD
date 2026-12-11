// Task 8: Fetch POST - Create a Post

document.querySelector("form").addEventListener("submit", ev => {
    ev.preventDefault();
    const title = document.getElementById("title").value;
    const body = document.getElementById("body").value;
    fetch("https://jsonplaceholder.typicode.com/posts", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({title, body, userId: 1})
    })
        .then(res => {
            // Status indicates what the server did with this request, in progress(1xx), a success (2xx), redirection (3xx), client error (4xx), or server error(5xx)
            console.log(res.status); 
            return res.json();
        })
        .then(data => {
            console.log(data.id);
            console.log(data);
        });
})