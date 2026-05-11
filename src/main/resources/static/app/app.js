(function() {
    'use strict';

    angular.module('schedulerApp', ['ui.router', 'toastr'])
        .config(config)
        .run(run);

    config.$inject = ['$stateProvider', '$urlRouterProvider', '$httpProvider'];
    function config($stateProvider, $urlRouterProvider, $httpProvider) {
        
        $urlRouterProvider.otherwise('/dashboard');

        $stateProvider
            .state('login', {
                url: '/login',
                templateUrl: 'app/components/login/login.html',
                controller: 'LoginController',
                controllerAs: 'vm',
                data: { public: true }
            })
            .state('dashboard', {
                url: '/dashboard',
                templateUrl: 'app/components/dashboard/dashboard.html',
                controller: 'DashboardController',
                controllerAs: 'vm'
            });

        // JWT Interceptor
        $httpProvider.interceptors.push(['$q', '$location', function($q, $location) {
            return {
                request: function(config) {
                    const token = localStorage.getItem('token');
                    if (token) {
                        config.headers.Authorization = 'Bearer ' + token;
                    }
                    return config;
                },
                responseError: function(response) {
                    if (response.status === 401) {
                        localStorage.removeItem('token');
                        $location.path('/login');
                    }
                    return $q.reject(response);
                }
            };
        }]);
    }

    run.$inject = ['$rootScope', '$state', '$timeout', 'AuthService'];
    function run($rootScope, $state, $timeout, AuthService) {
        $rootScope.$on('$stateChangeStart', function(event, toState) {
            if (toState.data && toState.data.public) {
                return;
            }

            if (!AuthService.isAuthenticated()) {
                event.preventDefault();
                $state.go('login');
            }
        });

        $rootScope.$on('$viewContentLoaded', function() {
            $timeout(function() {
                if (window.lucide) {
                    window.lucide.createIcons();
                }
            }, 100);
        });

        $rootScope.$on('$includeContentLoaded', function() {
            $timeout(function() {
                if (window.lucide) {
                    window.lucide.createIcons();
                }
            }, 100);
        });
    }
})();
