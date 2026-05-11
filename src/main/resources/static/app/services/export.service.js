(function() {
    'use strict';

    angular.module('schedulerApp')
        .factory('ExportService', ExportService);

    ExportService.$inject = [];
    function ExportService() {
        const service = {
            exportToPdf: exportToPdf
        };

        return service;

        function exportToPdf(cohortName, days, timeslots, entries) {
            const { jsPDF } = window.jspdf;
            const doc = new jsPDF('l', 'mm', 'a4');

            // Header
            doc.setFontSize(22);
            doc.setTextColor(139, 92, 246); // Primary 500
            doc.text('Antigravity Timetable', 14, 20);
            
            doc.setFontSize(14);
            doc.setTextColor(100, 116, 139); // Slate 500
            doc.text('Cohort: ' + cohortName, 14, 30);
            
            doc.setFontSize(10);
            doc.text('Generated on: ' + new Date().toLocaleString(), 14, 35);

            // Table Data Preparation
            const head = [['Time', ...days]];
            const body = timeslots.map(slot => {
                const row = [slot.displayCode];
                days.forEach(day => {
                    const entry = entries.find(e => e.dayOfWeek === day && e.timeslotId === slot.id);
                    if (entry) {
                        row.push(`${entry.moduleCode}\n${entry.roomCode}\n${entry.facultyName}`);
                    } else {
                        row.push('-');
                    }
                });
                return row;
            });

            // Generate Table
            doc.autoTable({
                head: head,
                body: body,
                startY: 45,
                theme: 'grid',
                headStyles: {
                    fillColor: [30, 41, 59], // Slate 800
                    textColor: [248, 250, 252], // Slate 50
                    fontSize: 10,
                    halign: 'center'
                },
                columnStyles: {
                    0: { fontStyle: 'bold', halign: 'center', fillColor: [241, 245, 249] }
                },
                styles: {
                    fontSize: 8,
                    cellPadding: 3,
                    overflow: 'linebreak',
                    halign: 'center',
                    valign: 'middle'
                },
                alternateRowStyles: {
                    fillColor: [248, 250, 252]
                }
            });

            doc.save(`Timetable_${cohortName.replace(/\s+/g, '_')}.pdf`);
        }
    }
})();
