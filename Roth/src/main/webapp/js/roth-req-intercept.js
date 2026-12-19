self.addEventListener('fetch', function (event) {
    event.respondWith(async function () {
		const selfUrl = new URL(self.location);
		let rothDesktopId = selfUrl.searchParams.get('rothDesktopId');
        let headers = new Headers()
        headers.append("Roth-Desktop-Id", rothDesktopId)
        return fetch(event.request, {headers: headers})
    }());
});