(function() {
    'use strict';

    angular.module('schedulerApp')
        .controller('LoginController', LoginController);

    LoginController.$inject = ['$state', 'AuthService', '$timeout'];
    function LoginController($state, AuthService, $timeout) {
        const vm = this;

        vm.email = '';
        vm.password = '';
        vm.loading = false;
        vm.error = null;

        vm.login = login;

        function login() {
            vm.loading = true;
            vm.error = null;

            AuthService.login(vm.email, vm.password)
                .then(function() {
                    $state.go('dashboard');
                })
                .catch(function(err) {
                    vm.error = (err.data && err.data.title) || 'Authentication failed. Please check your credentials.';
                })
                .finally(function() {
                    vm.loading = false;
                    $timeout(function() {
                        if (window.lucide) window.lucide.createIcons();
                    });
                });
        }
    }
})();
