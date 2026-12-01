function init() {
	return {
		data: {},
		page: '',

		async get(path) {
			const response = await fetch(path);
            if (!response.ok) {
                throw new Error('Network response was not ok ' + response.statusText);
            }
            this.data = await response.json();
		},

		async load(path) {
            const response = await fetch(path);
            if (!response.ok) {
                this.page = 'Page not found: Network response was not ok ' + response.statusText;
            }
            this.page = await response.text();
        },

        async logout() {
            const removeCookie = `quarkus-credential=; Max-Age=0;path=/`;
            document.cookie = removeCookie;
			window.location = '/pages/login';
        }
	}
}