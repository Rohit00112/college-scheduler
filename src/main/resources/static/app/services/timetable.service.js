(function() {
    'use strict';

    angular.module('schedulerApp')
        .factory('TimetableService', TimetableService);

    TimetableService.$inject = ['ApiService'];
    function TimetableService(ApiService) {
        const service = {
            getEntries: getEntries,
            createEntry: createEntry,
            updateEntry: updateEntry,
            deleteEntry: deleteEntry
        };

        return service;

        function getEntries(cohortId) {
            return ApiService.get('/timetable', { cohortId: cohortId });
        }

        function createEntry(data) {
            return ApiService.post('/timetable', data);
        }

        function updateEntry(id, data) {
            return ApiService.put('/timetable/' + id, data);
        }

        function deleteEntry(id) {
            return ApiService.delete('/timetable/' + id);
        }
    }
})();
