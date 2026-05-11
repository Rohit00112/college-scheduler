(function() {
    'use strict';

    angular.module('schedulerApp')
        .controller('TimetableController', TimetableController);

    TimetableController.$inject = ['TimetableService', 'ResourceService', 'ExportService', 'toastr', '$rootScope', '$timeout'];
    function TimetableController(TimetableService, ResourceService, ExportService, toastr, $rootScope, $timeout) {
        const vm = this;

        vm.days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
        vm.timeslots = [];
        vm.entries = [];
        vm.loading = false;
        vm.showModal = false;
        vm.editingEntry = null;
        vm.modalError = null;
        vm.modalLoading = false;
        
        vm.resources = {
            modules: [],
            faculty: [],
            rooms: []
        };

        vm.formData = {};

        // Methods
        vm.getEntry = getEntry;
        vm.getEntryStyle = getEntryStyle;
        vm.openAddModal = openAddModal;
        vm.editEntry = editEntry;
        vm.closeModal = closeModal;
        vm.saveEntry = saveEntry;
        vm.deleteEntry = deleteEntry;
        vm.onCellClick = onCellClick;
        vm.exportPdf = exportPdf;

        activate();

        function activate() {
            loadTimeslots();
            loadResources();
            
            // Watch for cohort changes from dashboard (parent scope)
            $rootScope.$watch(() => vm.selectedCohortId, (newId) => {
                if (newId) loadEntries(newId);
            });
            
            // Also watch parent scope if initialized via ng-include
            $rootScope.$watch(() => $rootScope.$stateParams.cohortId, (newId) => {
                 // if we had state params
            });
        }

        function loadTimeslots() {
            ResourceService.getTimeslots().then(data => {
                vm.timeslots = data;
                refreshIcons();
            });
        }

        function loadResources() {
            ResourceService.getModules().then(data => vm.resources.modules = data);
            ResourceService.getFaculty().then(data => vm.resources.faculty = data);
            ResourceService.getRooms().then(data => vm.resources.rooms = data);
        }

        function loadEntries(cohortId) {
            vm.loading = true;
            TimetableService.getEntries(cohortId).then(data => {
                vm.entries = data;
                vm.loading = false;
                refreshIcons();
            });
        }

        function getEntry(day, slotId) {
            return vm.entries.find(e => e.dayOfWeek === day && e.timeslotId === slotId);
        }

        function getEntryStyle(entry) {
            // Return different gradients based on module or random hash
            const styles = [
                'bg-gradient-to-br from-indigo-500 to-blue-600 text-white border-indigo-400',
                'bg-gradient-to-br from-violet-500 to-purple-600 text-white border-violet-400',
                'bg-gradient-to-br from-emerald-500 to-teal-600 text-white border-emerald-400',
                'bg-gradient-to-br from-amber-500 to-orange-600 text-white border-amber-400',
                'bg-gradient-to-br from-rose-500 to-pink-600 text-white border-rose-400'
            ];
            const index = (entry.moduleId || 0) % styles.length;
            return styles[index];
        }

        function onCellClick(day, slot) {
            if (getEntry(day, slot.id)) return;
            openAddModal(day, slot.id);
        }

        function openAddModal(day, slotId) {
            vm.editingEntry = null;
            vm.modalError = null;
            vm.formData = {
                cohortId: vm.selectedCohortId,
                dayOfWeek: day || 'MONDAY',
                timeslotId: slotId || (vm.timeslots[0] ? vm.timeslots[0].id : null)
            };
            vm.showModal = true;
            refreshIcons();
        }

        function editEntry(entry, event) {
            if (event) event.stopPropagation();
            vm.editingEntry = entry;
            vm.modalError = null;
            vm.formData = angular.copy(entry);
            vm.showModal = true;
            refreshIcons();
        }

        function closeModal() {
            vm.showModal = false;
            vm.formData = {};
        }

        function saveEntry() {
            vm.modalLoading = true;
            vm.modalError = null;

            const promise = vm.editingEntry 
                ? TimetableService.updateEntry(vm.editingEntry.id, vm.formData)
                : TimetableService.createEntry(vm.formData);

            promise.then(() => {
                toastr.success('Schedule updated successfully', 'Success');
                loadEntries(vm.selectedCohortId);
                closeModal();
            }).catch(err => {
                vm.modalError = (err.data && err.data.detail) || 'Failed to save entry';
                toastr.error(vm.modalError, 'Scheduling Error');
            }).finally(() => {
                vm.modalLoading = false;
            });
        }

        function deleteEntry() {
            if (!confirm('Are you sure you want to delete this class?')) return;
            
            vm.modalLoading = true;
            TimetableService.deleteEntry(vm.editingEntry.id).then(() => {
                toastr.success('Class removed from schedule', 'Deleted');
                loadEntries(vm.selectedCohortId);
                closeModal();
            }).catch(err => {
                toastr.error('Failed to delete entry', 'Error');
            }).finally(() => {
                vm.modalLoading = false;
            });
        }

        function exportPdf() {
            ResourceService.getCohorts().then(cohorts => {
                const c = cohorts.find(h => h.id == vm.selectedCohortId);
                ExportService.exportToPdf(c ? c.displayCode : 'Global', vm.days, vm.timeslots, vm.entries);
            });
        }

        function refreshIcons() {
            $timeout(() => {
                if (window.lucide) window.lucide.createIcons();
            }, 100);
        }
    }
})();
