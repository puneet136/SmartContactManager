function toggleSidebar() {
    const sidebar = document.querySelector('.sidebar');
    const content = document.querySelector('.content');
    sidebar.classList.toggle('active');
    if (content) {
        content.classList.toggle('shrink');
    }
}

const search = () => {
    let query = $("#search-input").val();

    if (query === '') {
        $(".search-result").hide();
    } else {
        console.log(query);

        // Send request to backend
        let url = `http://localhost:8080/search/${query}`;

        fetch(url)
            .then(response => response.json())
            .then(data => {
                let text = '<div class="list-group">';
                data.forEach(contact => {
                    text += `<a href='/user/${contact.cId}/contact' class="list-group-item list-group-item-action">${contact.name}</a>`;
                });
                text += '</div>';

                $(".search-input").html(text);
                $(".search-input").show();
            });
    }
};
