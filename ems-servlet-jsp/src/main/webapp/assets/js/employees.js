$(function () {
    const contextPath = $('body').data('context-path') || '';
    const userRole = $('body').data('role') || 'USER';
    const $searchInput = $('#searchInput');
    const $tableBody = $('#employeeTableBody');
    const $pagination = $('#paginationControls');

    let currentPage = parseInt($pagination.data('current-page'), 10) || 1;
    let totalPages = parseInt($pagination.data('total-pages'), 10) || 1;
    let debounceTimer = null;

    function escapeHtml(str) {
        if (str === null || str === undefined) {
            return '';
        }
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function renderRows(items) {
        $tableBody.empty();
        if (!items || items.length === 0) {
            $tableBody.append('<tr><td colspan="9">No employees found.</td></tr>');
            return;
        }

        items.forEach(function (emp) {
            let actionsHtml = '<a class="btn btn-sm btn-outline" href="' + contextPath + '/employees/edit?id=' + emp.id + '">Edit</a>';
            if (userRole === 'ADMIN') {
                actionsHtml += ' <form method="post" action="' + contextPath + '/employees/delete" class="inline-delete-form" onsubmit="return confirm(\'Delete this employee?\');">'
                    + '<input type="hidden" name="id" value="' + emp.id + '">'
                    + '<button type="submit" class="btn btn-sm btn-danger">Delete</button>'
                    + '</form>';
            }

            const row = '<tr>'
                + '<td>' + emp.id + '</td>'
                + '<td>' + escapeHtml(emp.name) + '</td>'
                + '<td>' + escapeHtml(emp.email) + '</td>'
                + '<td>' + escapeHtml(emp.phone) + '</td>'
                + '<td>' + escapeHtml(emp.departmentName) + '</td>'
                + '<td>' + escapeHtml(emp.salary) + '</td>'
                + '<td>' + escapeHtml(emp.annualBonus) + '</td>'
                + '<td><span class="badge">' + escapeHtml(emp.status) + '</span></td>'
                + '<td class="row-actions">' + actionsHtml + '</td>'
                + '</tr>';
            $tableBody.append(row);
        });
    }

    function updatePagination(data) {
        currentPage = data.page;
        totalPages = data.totalPages;
        $('#pageNumLabel').text(currentPage);
        $('#totalPagesLabel').text(totalPages);
        $('#totalCountLabel').text(data.totalCount);
        $('#prevPageBtn').prop('disabled', currentPage <= 1);
        $('#nextPageBtn').prop('disabled', currentPage >= totalPages);
    }

    function fetchEmployees(page) {
        const q = $searchInput.val() || '';
        $.ajax({
            url: contextPath + '/api/employees/search',
            method: 'GET',
            dataType: 'json',
            data: { q: q, page: page, size: 5 },
            success: function (data) {
                renderRows(data.items);
                updatePagination(data);
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    window.location.href = contextPath + '/login';
                }
            }
        });
    }

    $('#searchBtn').on('click', function () {
        fetchEmployees(1);
    });

    $searchInput.on('input', function () {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(function () {
            fetchEmployees(1);
        }, 250);
    });

    $('#prevPageBtn').on('click', function () {
        if (currentPage > 1) {
            fetchEmployees(currentPage - 1);
        }
    });

    $('#nextPageBtn').on('click', function () {
        if (currentPage < totalPages) {
            fetchEmployees(currentPage + 1);
        }
    });

    updatePagination({ page: currentPage, totalPages: totalPages, totalCount: $('#totalCountLabel').text() });
});
