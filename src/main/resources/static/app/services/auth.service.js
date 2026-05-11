(function() {
    'use strict';

    angular.module('schedulerApp')
        .factory('AuthService', AuthService);

    AuthService.$inject = ['$http', '$q'];
    function AuthService($http, $q) {
        const service = {
            login: login,
            logout: logout,
            isAuthenticated: isAuthenticated,
            getUser: getUser
        };

        return service;

        function login(username, password) {
            // Backend expects 'username' (which is email) and 'password'
            return $http.post('/api/v1/auth/login', {
                email: username,
                password: password
            }).then(function(res) {
                localStorage.setItem('token', res.data.accessToken);
                localStorage.setItem('user', JSON.stringify(res.data.user));
                return res.data;
            });
        }

        function logout() {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
        }

        function isAuthenticated() {
            return !!localStorage.getItem('token');
        }

        function getUser() {
            const user = localStorage.getItem('user');
            return user ? JSON.parse(user) : null;
        }
    }
})();
