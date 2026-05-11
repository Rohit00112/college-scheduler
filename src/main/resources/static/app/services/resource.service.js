(function() {
    'use strict';

    angular.module('schedulerApp')
        .factory('ResourceService', ResourceService);

    ResourceService.$inject = ['ApiService'];
    function ResourceService(ApiService) {
        const service = {
            getDepartments: () => ApiService.get('/departments'),
            getPrograms: () => ApiService.get('/programs'),
            getRooms: () => ApiService.get('/rooms'),
            getFaculty: () => ApiService.get('/faculty'),
            getModules: () => ApiService.get('/modules'),
            getCohorts: () => ApiService.get('/cohorts'),
            getTimeslots: () => ApiService.get('/timeslots')
        };

        return service;
    }
})();
