/**
 * InControl Food Safety Platform - Main Application JavaScript
 * Vanilla JS - No jQuery or frameworks required
 */

(function () {
  'use strict';

  // -------------------------------------------------------------------------
  // DOM Ready
  // -------------------------------------------------------------------------
  function domReady(fn) {
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', fn);
    } else {
      fn();
    }
  }

  // -------------------------------------------------------------------------
  // Sidebar Toggle (Mobile)
  // -------------------------------------------------------------------------
  function initSidebarToggle() {
    const sidebar = document.querySelector('.sidebar');
    const sidebarToggle = document.querySelector('.sidebar-toggle');
    const overlay = document.querySelector('.sidebar-overlay');

    if (!sidebar || !sidebarToggle) return;

    function openSidebar() {
      sidebar.classList.add('open');
      if (overlay) {
        overlay.classList.add('active');
        overlay.style.pointerEvents = 'auto';
      }
      document.body.style.overflow = 'hidden';
    }

    function closeSidebar() {
      sidebar.classList.remove('open');
      if (overlay) {
        overlay.classList.remove('active');
        overlay.style.pointerEvents = 'none';
      }
      document.body.style.overflow = '';
    }

    sidebarToggle.addEventListener('click', function () {
      sidebar.classList.contains('open') ? closeSidebar() : openSidebar();
    });

    if (overlay) {
      overlay.addEventListener('click', closeSidebar);
    }

    // Close on escape
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && sidebar.classList.contains('open')) {
        closeSidebar();
      }
    });
  }

  // -------------------------------------------------------------------------
  // Notification Dropdown Toggle
  // -------------------------------------------------------------------------
  function initNotificationDropdown() {
    const btn = document.querySelector('.header-notifications-btn');
    const dropdown = document.querySelector('.notification-dropdown');

    if (!btn || !dropdown) return;

    btn.addEventListener('click', function (e) {
      e.stopPropagation();
      dropdown.classList.toggle('active');
    });

    document.addEventListener('click', function () {
      dropdown.classList.remove('active');
    });

    dropdown.addEventListener('click', function (e) {
      e.stopPropagation();
    });
  }

  // -------------------------------------------------------------------------
  // Auto-dismiss Alerts (5 seconds)
  // -------------------------------------------------------------------------
  function initAutoDismissAlerts() {
    const alerts = document.querySelectorAll('.alert[data-auto-dismiss]');
    const dismissDelay = 5000;

    alerts.forEach(function (alert) {
      setTimeout(function () {
        alert.style.opacity = '0';
        alert.style.transform = 'translateY(-8px)';
        setTimeout(function () {
          alert.remove();
        }, 200);
      }, dismissDelay);
    });
  }

  // -------------------------------------------------------------------------
  // Confirm Delete Dialogs
  // -------------------------------------------------------------------------
  function confirmDelete(options) {
    const {
      message = 'Are you sure you want to delete this item?',
      title = 'Confirm Delete',
      confirmText = 'Delete',
      cancelText = 'Cancel',
      onConfirm,
      onCancel,
      danger = true
    } = options;

    const overlay = document.createElement('div');
    overlay.className = 'modal-overlay';

    overlay.innerHTML =
      '<div class="modal">' +
      '<h3 class="modal-title">' +
      escapeHtml(title) +
      '</h3>' +
      '<p class="modal-body">' +
      escapeHtml(message) +
      '</p>' +
      '<div class="modal-actions">' +
      '<button type="button" class="btn btn-outline-primary btn-cancel">' +
      escapeHtml(cancelText) +
      '</button>' +
      '<button type="button" class="btn ' +
      (danger ? 'btn-danger' : 'btn-primary') +
      ' btn-confirm">' +
      escapeHtml(confirmText) +
      '</button>' +
      '</div>' +
      '</div>';

    document.body.appendChild(overlay);
    requestAnimationFrame(function () {
      overlay.classList.add('active');
    });

    function close() {
      overlay.classList.remove('active');
      setTimeout(function () {
        overlay.remove();
      }, 200);
    }

    overlay.querySelector('.btn-cancel').addEventListener('click', function () {
      close();
      if (typeof onCancel === 'function') onCancel();
    });

    overlay.querySelector('.btn-confirm').addEventListener('click', function () {
      close();
      if (typeof onConfirm === 'function') onConfirm();
    });

    overlay.addEventListener('click', function (e) {
      if (e.target === overlay) {
        close();
        if (typeof onCancel === 'function') onCancel();
      }
    });
  }

  // Bind data-confirm-delete attributes
  function initConfirmDeleteBindings() {
    document.addEventListener('click', function (e) {
      const el = e.target.closest('[data-confirm-delete]');
      if (!el) return;

      e.preventDefault();
      const href = el.getAttribute('href');
      const message = el.getAttribute('data-confirm-delete') || 'Are you sure you want to delete this item?';

      confirmDelete({
        message: message,
        onConfirm: function () {
          if (href) window.location.href = href;
          else if (el.form) el.form.submit();
        }
      });
    });
  }

  // -------------------------------------------------------------------------
  // PIN Input Handler (4-digit, auto-submit)
  // -------------------------------------------------------------------------
  function initPinInput(container, options) {
    const { length = 4, onComplete } = options || {};
    const inputs = container.querySelectorAll('.pin-input');

    if (!inputs.length) return;

    inputs.forEach(function (input, index) {
      input.addEventListener('input', function () {
        const val = this.value.replace(/\D/g, '').slice(-1);
        this.value = val;

        if (val && index < inputs.length - 1) {
          inputs[index + 1].focus();
        }

        const fullPin = Array.from(inputs)
          .map(function (i) {
            return i.value;
          })
          .join('');
        if (fullPin.length === length && typeof onComplete === 'function') {
          onComplete(fullPin);
        }
      });

      input.addEventListener('keydown', function (e) {
        if (e.key === 'Backspace' && !this.value && index > 0) {
          inputs[index - 1].focus();
        }
      });

      input.addEventListener('paste', function (e) {
        e.preventDefault();
        const pasted = (e.clipboardData || window.clipboardData).getData('text').replace(/\D/g, '').slice(0, length);
        Array.from(inputs).forEach(function (inp, i) {
          inp.value = pasted[i] || '';
        });
        const idx = Math.min(pasted.length, inputs.length - 1);
        inputs[idx].focus();
        const fullPin = Array.from(inputs)
          .map(function (i) {
            return i.value;
          })
          .join('');
        if (fullPin.length === length && typeof onComplete === 'function') {
          onComplete(fullPin);
        }
      });
    });
  }

  // -------------------------------------------------------------------------
  // Temperature Input Validation
  // -------------------------------------------------------------------------
  function initTemperatureValidation(inputs, options) {
    const { min = 0, max = 100, safeMin = 4, safeMax = 60 } = options || {};

    const validate = function (input) {
      const val = parseFloat(input.value);
      if (isNaN(val) || input.value === '') {
        input.classList.remove('temperature-invalid');
        return;
      }
      if (val < min || val > max) {
        input.classList.add('temperature-invalid');
      } else {
        input.classList.remove('temperature-invalid');
      }
    };

    let elements;
    if (typeof inputs === 'string') {
      elements = document.querySelectorAll(inputs);
    } else if (inputs instanceof HTMLElement) {
      elements = [inputs];
    } else {
      elements = inputs || [];
    }

    Array.from(elements).forEach(function (input) {
      input.addEventListener('blur', function () {
        validate(this);
      });
      input.addEventListener('input', function () {
        validate(this);
      });
      validate(input);
    });
  }

  // -------------------------------------------------------------------------
  // AJAX Helper
  // -------------------------------------------------------------------------
  function ajax(url, options) {
    const {
      method = 'GET',
      body = null,
      headers = {},
      contentType = 'application/json'
    } = options || {};

    const defaultHeaders = {
      Accept: 'application/json',
      'Content-Type': contentType
    };

    const fetchOptions = {
      method: method,
      headers: Object.assign({}, defaultHeaders, headers)
    };

    if (body && method !== 'GET') {
      fetchOptions.body = contentType === 'application/json' ? JSON.stringify(body) : body;
    }

    return fetch(url, fetchOptions).then(function (res) {
      const ct = res.headers.get('Content-Type') || '';
      if (ct.includes('application/json')) {
        return res.json().then(function (data) {
          if (!res.ok) throw { status: res.status, data: data };
          return data;
        });
      }
      if (!res.ok) throw { status: res.status };
      return res.text();
    });
  }

  // -------------------------------------------------------------------------
  // Chart Initialization (Chart.js)
  // -------------------------------------------------------------------------
  function initChart(canvasId, config) {
    if (typeof Chart === 'undefined') {
      console.warn('Chart.js not loaded. Add: <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>');
      return null;
    }
    const canvas = document.getElementById(canvasId);
    if (!canvas) return null;
    return new Chart(canvas.getContext('2d'), config);
  }

  // -------------------------------------------------------------------------
  // Form Builder (Drag & Drop)
  // -------------------------------------------------------------------------
  const formBuilderFieldTypes = [
    { type: 'text', label: 'Text', icon: '📝' },
    { type: 'number', label: 'Number', icon: '🔢' },
    { type: 'temperature', label: 'Temperature', icon: '🌡️' },
    { type: 'checkbox', label: 'Checkbox', icon: '☑️' },
    { type: 'dropdown', label: 'Dropdown', icon: '📋' },
    { type: 'textarea', label: 'Text Area', icon: '📄' },
    { type: 'date', label: 'Date', icon: '📅' },
    { type: 'time', label: 'Time', icon: '⏰' }
  ];

  function initFormBuilder(container, options) {
    const { onSave, saveUrl } = options || {};
    const palette = container.querySelector('.form-builder-palette');
    const dropZone = container.querySelector('.form-builder-drop-zone');
    const propertiesPanel = container.querySelector('.form-builder-properties');

    if (!palette || !dropZone) return;

    let fields = [];
    let selectedField = null;

    function renderPalette() {
      palette.innerHTML =
        '<h4>Field Types</h4>' +
        formBuilderFieldTypes
          .map(
            function (ft) {
              return (
                '<div class="form-builder-field-type" draggable="true" data-type="' +
                ft.type +
                '">' +
                ft.icon +
                ' ' +
                ft.label +
                '</div>'
              );
            }
          )
          .join('');

      palette.querySelectorAll('.form-builder-field-type').forEach(function (el) {
        el.addEventListener('dragstart', function (e) {
          e.dataTransfer.setData('application/json', JSON.stringify({ type: el.dataset.type }));
          e.dataTransfer.effectAllowed = 'copy';
        });
      });
    }

    function createField(config) {
      const id = 'field-' + Date.now() + '-' + Math.random().toString(36).slice(2);
      return Object.assign(
        {
          id: id,
          type: 'text',
          label: 'New Field',
          required: false,
          options: [],
          min: null,
          max: null
        },
        config
      );
    }

    function renderField(field) {
      const type = field.type || 'text';
      const label = field.label || 'Field';
      let inputHtml = '';
      switch (type) {
        case 'checkbox':
          inputHtml = '<input type="checkbox" disabled>';
          break;
        case 'dropdown':
          inputHtml =
            '<select disabled><option>' +
            (field.options && field.options.length ? field.options.join('</option><option>') : 'Option 1') +
            '</option></select>';
          break;
        case 'textarea':
          inputHtml = '<textarea disabled placeholder="' + escapeHtml(label) + '"></textarea>';
          break;
        default:
          inputHtml = '<input type="' + (type === 'number' || type === 'temperature' ? 'number' : type) + '" disabled placeholder="' + escapeHtml(label) + '">';
      }
      return (
        '<div class="form-builder-field' +
        (selectedField && selectedField.id === field.id ? ' selected' : '') +
        '" data-id="' +
        field.id +
        '" draggable="true">' +
        '<label>' +
        escapeHtml(label) +
        (field.required ? ' *' : '') +
        '</label>' +
        inputHtml +
        '</div>'
      );
    }

    function renderDropZone() {
      dropZone.innerHTML = fields.length
        ? fields.map(renderField).join('')
        : '<p style="color: var(--color-gray-500); text-align: center; padding: 2rem;">Drag fields here</p>';

      dropZone.querySelectorAll('.form-builder-field').forEach(function (el) {
        const id = el.dataset.id;
        el.addEventListener('click', function (e) {
          e.stopPropagation();
          selectedField = fields.find(function (f) {
            return f.id === id;
          });
          renderDropZone();
          renderProperties();
        });
        el.addEventListener('dragstart', function (e) {
          e.dataTransfer.setData('application/json', JSON.stringify({ id: id }));
          e.dataTransfer.effectAllowed = 'move';
          el.classList.add('dragging');
        });
        el.addEventListener('dragend', function () {
          el.classList.remove('dragging');
        });
        el.addEventListener('dragover', function (e) {
          e.preventDefault();
          e.dataTransfer.dropEffect = 'move';
        });
        el.addEventListener('drop', function (e) {
          e.preventDefault();
          const data = JSON.parse(e.dataTransfer.getData('application/json') || '{}');
          if (data.id) {
            const idx = fields.findIndex(function (f) {
              return f.id === data.id;
            });
            const targetIdx = fields.findIndex(function (f) {
              return f.id === el.dataset.id;
            });
            if (idx >= 0 && targetIdx >= 0 && idx !== targetIdx) {
              const item = fields.splice(idx, 1)[0];
              fields.splice(targetIdx, 0, item);
              renderDropZone();
            }
          }
        });
      });
    }

    function renderProperties() {
      if (!propertiesPanel) return;
      if (!selectedField) {
        propertiesPanel.innerHTML = '<h4>Select a field</h4><p style="color: var(--color-gray-500); font-size: 0.875rem;">Click a field to edit its properties.</p>';
        return;
      }

      const f = selectedField;
      propertiesPanel.innerHTML =
        '<h4>Field Properties</h4>' +
        '<div class="form-group">' +
        '<label class="form-label">Label</label>' +
        '<input type="text" class="form-control" id="fb-label" value="' +
        escapeHtml(f.label) +
        '">' +
        '</div>' +
        '<div class="form-group">' +
        '<label class="form-check"><input type="checkbox" id="fb-required" ' +
        (f.required ? 'checked' : '') +
        '> Required</label>' +
        '</div>' +
        (f.type === 'dropdown'
          ? '<div class="form-group"><label class="form-label">Options (comma-separated)</label><input type="text" class="form-control" id="fb-options" value="' +
            escapeHtml((f.options || []).join(', ')) +
            '"></div>'
          : '') +
        ((f.type === 'number' || f.type === 'temperature')
          ? '<div class="form-group"><label class="form-label">Min</label><input type="number" class="form-control" id="fb-min" value="' +
            (f.min != null ? f.min : '') +
            '"></div><div class="form-group"><label class="form-label">Max</label><input type="number" class="form-control" id="fb-max" value="' +
            (f.max != null ? f.max : '') +
            '"></div>'
          : '') +
        '<div class="form-group">' +
        '<button type="button" class="btn btn-danger btn-sm" id="fb-remove">Remove Field</button>' +
        '</div>';

      propertiesPanel.querySelector('#fb-label').addEventListener('input', function () {
        f.label = this.value;
        renderDropZone();
      });
      propertiesPanel.querySelector('#fb-required').addEventListener('change', function () {
        f.required = this.checked;
        renderDropZone();
      });
      if (f.type === 'dropdown') {
        propertiesPanel.querySelector('#fb-options').addEventListener('input', function () {
          f.options = this.value.split(',').map(function (s) {
            return s.trim();
          });
          renderDropZone();
        });
      }
      if (f.type === 'number' || f.type === 'temperature') {
        const minEl = propertiesPanel.querySelector('#fb-min');
        const maxEl = propertiesPanel.querySelector('#fb-max');
        if (minEl) {
          minEl.addEventListener('input', function () {
            f.min = this.value === '' ? null : parseFloat(this.value);
          });
        }
        if (maxEl) {
          maxEl.addEventListener('input', function () {
            f.max = this.value === '' ? null : parseFloat(this.value);
          });
        }
      }
      propertiesPanel.querySelector('#fb-remove').addEventListener('click', function () {
        fields = fields.filter(function (x) {
          return x.id !== f.id;
        });
        selectedField = null;
        renderDropZone();
        renderProperties();
      });
    }

    dropZone.addEventListener('dragover', function (e) {
      e.preventDefault();
      e.dataTransfer.dropEffect = 'copy';
      dropZone.classList.add('drag-over');
    });
    dropZone.addEventListener('dragleave', function () {
      dropZone.classList.remove('drag-over');
    });
    dropZone.addEventListener('drop', function (e) {
      e.preventDefault();
      dropZone.classList.remove('drag-over');
      try {
        const data = JSON.parse(e.dataTransfer.getData('application/json') || '{}');
        if (data.type) {
          const ft = formBuilderFieldTypes.find(function (x) {
            return x.type === data.type;
          });
          const field = createField({
            type: data.type,
            label: (ft && ft.label) || data.type
          });
          fields.push(field);
          selectedField = field;
          renderDropZone();
          renderProperties();
        }
      } catch (err) {
        console.error(err);
      }
    });

    dropZone.addEventListener('click', function (e) {
      if (e.target === dropZone || e.target.tagName === 'P') {
        selectedField = null;
        renderProperties();
      }
    });

    renderPalette();
    renderDropZone();
    renderProperties();

    window.formBuilderSave = function () {
      const json = JSON.stringify(fields);
      if (typeof onSave === 'function') {
        onSave(fields);
      }
      if (saveUrl) {
        ajax(saveUrl, { method: 'POST', body: { form: fields } }).then(function () {
          toast('Form saved successfully', 'success');
        });
      }
      return json;
    };
  }

  // -------------------------------------------------------------------------
  // Live Notification Polling
  // -------------------------------------------------------------------------
  function initNotificationPolling() {
    const badge = document.querySelector('.notification-badge');
    const interval = 30000;

    function poll() {
      ajax('/api/notifications/unread')
        .then(function (data) {
          const count = (data && (data.count ?? data.unread ?? data.length)) || 0;
          if (badge) {
            badge.textContent = count > 99 ? '99+' : count;
            badge.style.display = count > 0 ? 'flex' : 'none';
          }
        })
        .catch(function () {});
    }

    poll();
    setInterval(poll, interval);
  }

  // -------------------------------------------------------------------------
  // DataTable-like Search/Filter
  // -------------------------------------------------------------------------
  function initTableSearch(tableContainer, options) {
    const { inputSelector = '.table-search input', tableSelector = '.table', debounceMs = 200 } = options || {};
    const container = typeof tableContainer === 'string' ? document.querySelector(tableContainer) : tableContainer;
    if (!container) return;

    const input = container.querySelector(inputSelector);
    const table = container.querySelector(tableSelector);
    if (!input || !table) return;

    let debounceTimer;
    input.addEventListener('input', function () {
      clearTimeout(debounceTimer);
      debounceTimer = setTimeout(function () {
        const term = input.value.toLowerCase().trim();
        const rows = table.querySelectorAll('tbody tr');
        rows.forEach(function (row) {
          const text = row.textContent.toLowerCase();
          row.style.display = term === '' || text.includes(term) ? '' : 'none';
        });
      }, debounceMs);
    });
  }

  // -------------------------------------------------------------------------
  // Toast Notification
  // -------------------------------------------------------------------------
  function toast(message, type) {
    type = type || 'info';
    let container = document.querySelector('.toast-container');
    if (!container) {
      container = document.createElement('div');
      container.className = 'toast-container';
      document.body.appendChild(container);
    }

    const el = document.createElement('div');
    el.className = 'toast toast-' + type;
    el.innerHTML = '<span>' + escapeHtml(message) + '</span>';
    container.appendChild(el);

    setTimeout(function () {
      el.style.opacity = '0';
      el.style.transform = 'translateX(100%)';
      setTimeout(function () {
        el.remove();
      }, 200);
    }, 4000);
  }

  // -------------------------------------------------------------------------
  // Date/Time Formatting Helpers
  // -------------------------------------------------------------------------
  const dateTimeUtils = {
    formatDate: function (d) {
      if (!d) return '';
      const date = d instanceof Date ? d : new Date(d);
      if (isNaN(date)) return '';
      return date.toLocaleDateString();
    },
    formatTime: function (d) {
      if (!d) return '';
      const date = d instanceof Date ? d : new Date(d);
      if (isNaN(date)) return '';
      return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    },
    formatDateTime: function (d) {
      if (!d) return '';
      const date = d instanceof Date ? d : new Date(d);
      if (isNaN(date)) return '';
      return date.toLocaleString();
    },
    formatRelative: function (d) {
      if (!d) return '';
      const date = d instanceof Date ? d : new Date(d);
      if (isNaN(date)) return '';
      const now = new Date();
      const diff = now - date;
      const sec = Math.floor(diff / 1000);
      const min = Math.floor(sec / 60);
      const hr = Math.floor(min / 60);
      const day = Math.floor(hr / 24);
      if (day > 0) return day + ' day' + (day > 1 ? 's' : '') + ' ago';
      if (hr > 0) return hr + ' hour' + (hr > 1 ? 's' : '') + ' ago';
      if (min > 0) return min + ' min ago';
      return 'Just now';
    }
  };

  // -------------------------------------------------------------------------
  // Export Table to CSV
  // -------------------------------------------------------------------------
  function exportTableToCsv(table, filename) {
    const el = typeof table === 'string' ? document.querySelector(table) : table;
    if (!el || el.tagName !== 'TABLE') return;

    const rows = [];
    el.querySelectorAll('tr').forEach(function (tr) {
      const cells = [];
      tr.querySelectorAll('th, td').forEach(function (cell) {
        let text = cell.textContent.trim();
        if (text.includes(',') || text.includes('"') || text.includes('\n')) {
          text = '"' + text.replace(/"/g, '""') + '"';
        }
        cells.push(text);
      });
      rows.push(cells.join(','));
    });

    const csv = rows.join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = (filename || 'export') + '.csv';
    link.click();
    URL.revokeObjectURL(link.href);
  }

  // -------------------------------------------------------------------------
  // Utilities
  // -------------------------------------------------------------------------
  function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
  }

  // -------------------------------------------------------------------------
  // Initialize on DOM Ready
  // -------------------------------------------------------------------------
  domReady(function () {
    initSidebarToggle();
    initNotificationDropdown();
    initAutoDismissAlerts();
    initConfirmDeleteBindings();

    // PIN inputs
    document.querySelectorAll('.pin-input-group').forEach(function (group) {
      initPinInput(group, { length: 4 });
    });

    // Temperature validation
    initTemperatureValidation('.form-control[data-temperature]', {
      min: -20,
      max: 200,
      safeMin: 0,
      safeMax: 100
    });

    // Form builder
    const fb = document.querySelector('.form-builder');
    if (fb) initFormBuilder(fb);

    // Notification polling
    if (document.querySelector('.notification-badge')) {
      initNotificationPolling();
    }

    // Table search
    document.querySelectorAll('.table-container').forEach(function (tc) {
      if (tc.querySelector('.table-search')) {
        initTableSearch(tc);
      }
    });

    // Card entrance animations
    document.querySelectorAll('.dashboard-grid .card').forEach(function (card, i) {
      card.classList.add('animate-in');
    });
  });

  // -------------------------------------------------------------------------
  // Public API
  // -------------------------------------------------------------------------
  window.InControl = {
    confirmDelete: confirmDelete,
    initPinInput: initPinInput,
    initTemperatureValidation: initTemperatureValidation,
    ajax: ajax,
    initChart: initChart,
    initFormBuilder: initFormBuilder,
    initTableSearch: initTableSearch,
    toast: toast,
    dateTime: dateTimeUtils,
    exportTableToCsv: exportTableToCsv
  };
})();
