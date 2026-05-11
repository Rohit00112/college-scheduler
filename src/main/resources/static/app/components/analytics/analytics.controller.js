(function() {
    'use strict';

    angular.module('schedulerApp')
        .controller('AnalyticsController', AnalyticsController);

    AnalyticsController.$inject = ['$timeout'];
    function AnalyticsController($timeout) {
        const vm = this;

        vm.stats = {
            roomUtilization: 68,
            facultyLoad: 82,
            activeModules: 24,
            conflictsPrevented: 156
        };

        activate();

        function activate() {
            $timeout(initializeCharts, 100);
        }

        function initializeCharts() {
            // Resource Distribution Chart
            const resourceCtx = document.getElementById('resourceChart').getContext('2d');
            new Chart(resourceCtx, {
                type: 'bar',
                data: {
                    labels: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'],
                    datasets: [{
                        label: 'Scheduled Hours',
                        data: [42, 38, 45, 40, 35, 12],
                        backgroundColor: 'rgba(139, 92, 246, 0.5)',
                        borderColor: 'rgb(139, 92, 246)',
                        borderWidth: 2,
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false }
                    },
                    scales: {
                        y: { 
                            beginAtZero: true,
                            grid: { color: 'rgba(255, 255, 255, 0.05)' },
                            ticks: { color: '#64748b' }
                        },
                        x: {
                            grid: { display: false },
                            ticks: { color: '#64748b' }
                        }
                    }
                }
            });

            // Room Type Chart
            const roomCtx = document.getElementById('roomTypeChart').getContext('2d');
            new Chart(roomCtx, {
                type: 'doughnut',
                data: {
                    labels: ['Lecture Hall', 'Computer Lab', 'Seminar Room'],
                    datasets: [{
                        data: [55, 30, 15],
                        backgroundColor: [
                            'rgba(139, 92, 246, 0.8)',
                            'rgba(16, 185, 129, 0.8)',
                            'rgba(245, 158, 11, 0.8)'
                        ],
                        borderWidth: 0
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'bottom',
                            labels: { color: '#64748b', padding: 20, font: { weight: 'bold' } }
                        }
                    },
                    cutout: '70%'
                }
            });

            if (window.lucide) window.lucide.createIcons();
        }
    }
})();
