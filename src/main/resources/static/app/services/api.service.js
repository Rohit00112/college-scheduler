(function() {
    'use strict';

    angular.module('schedulerApp')
        .factory('ApiService', ApiService);

    ApiService.$inject = ['$http'];
    function ApiService($http) {
        const BASE_URL = '/api/v1';

        const service = {
            get: get,
            post: post,
            put: put,
            patch: patch,
            delete: remove
        };

        return service;

        function get(url, params) {
            return $http.get(BASE_URL + url, { params: params }).then(getData);
        }

        function post(url, data) {
            return $http.post(BASE_URL + url, data).then(getData);
        }

        function put(url, data) {
            return $http.put(BASE_URL + url, data).then(getData);
        }

        function patch(url, data) {
            return $http.patch(BASE_URL + url, data).then(getData);
        }

        function remove(url) {
            return $http.delete(BASE_URL + url).then(getData);
        }

        function getData(res) {
            return res.data;
        }
    }
})();
