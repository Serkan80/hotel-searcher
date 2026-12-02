function init() {
	return {
		data: {},
		page: '',

		async get(path) {
			this.data = await http.get(path);
		},

		async load(path) {
            const response = await http.get(path);
            if (!response.ok) {
                this.page = 'Page not found: Network response was not ok ' + response.statusText;
            }
            this.page = await response.text();
        },

        async logout() {
            await http.post('/api/auth/logout');
            location.reload();
        }
	}
}