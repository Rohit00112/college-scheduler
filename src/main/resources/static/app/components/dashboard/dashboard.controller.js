(function() {
    'use strict';

    angular.module('schedulerApp')
        .controller('DashboardController', DashboardController);

    DashboardController.$inject = ['$state', 'AuthService', 'ResourceService', '$timeout'];
    function DashboardController($state, AuthService, ResourceService, $timeout) {
        const vm = this;

        vm.user = AuthService.getUser();
        vm.activeTab = 'timetable';
        vm.departments = [];
        vm.cohorts = [];
        vm.selectedDeptId = null;
        vm.selectedCohortId = null;

        vm.logout = logout;

        activate();

        function activate() {
            loadResources();
            $timeout(function() {
                if (window.lucide) window.lucide.createIcons();
            });
        }

        function loadResources() {
            ResourceService.getDepartments().then(function(data) {
                vm.departments = data;
                if (data.length > 0) vm.selectedDeptId = data[0].id;
            });
            ResourceService.getCohorts().then(function(data) {
                vm.cohorts = data;
            });
        }

        function logout() {
            AuthService.logout();
            $state.go('login');
        }
    }
})();
