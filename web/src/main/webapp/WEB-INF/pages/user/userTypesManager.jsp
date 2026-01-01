<%--
  ~  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
  ~  All Rights Reserved.
  ~ <p/>
  ~ These materials are unpublished, proprietary, confidential source code of
  ~ hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
  ~ of hSenid Mobile Solutions (Pvt) Limited.
  ~ <p/>
  ~ hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
  ~ property rights in these materials.
  ~
  --%>

<%--
  Created by IntelliJ IDEA.
  User: kusala
  Date: 9/29/15
  Time: 3:34 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<hms:twrapper>

    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_USER_MANAGER}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery.form.js" />"></script>
        <script src="<c:url value="/js/bootstrap-table.js" />"></script>
    </jsp:attribute>


  <jsp:attribute name="page_heading">
      <div class="row">
          <div class="col-md-9">
              <h3 class="page-title">
                  <fmt:message key="user.type.page.title"/>
                  <small><fmt:message key="user.type.page.description"/></small>
              </h3>
          </div>
          <div class="col-md-3 page-top-right">
              <security:authorize access="hasRole('ROLE_EDIT_USERS')">
                  <a href="#" class="btn btn-default btn-theme pull-right" data-toggle='modal'
                     data-target='#addTypeModal'>
                      <fmt:message key="user.type.page.button.create.value"/>
                      &nbsp;<i class="fa fa-plus"></i>
                  </a>
              </security:authorize>
          </div>
      </div>
  </jsp:attribute>

  <jsp:attribute name="page_body">
                <div id="table-row" class="row">
                    <div id="table-col" class="col-md-12">
                        <table id="roles-table"
                               data-toggle="table"
                               data-striped="true"
                               data-side-pagination="server"
                               data-pagination="true"
                               data-search="true"
                               data-show-refresh="true"
                               data-row-style="rowStyle">
                            <thead>
                            <tr>
                                <th data-field="name" data-sortable="true"><fmt:message
                                        key="user.type.page.table.types.column.type"/></th>
                                <th data-field="permissionList" data-formatter="rolePermissionOperateFormatter">
                                    <fmt:message key="user.type.page.table.types.column.permissions"/></th>
                                <security:authorize access="hasRole('ROLE_EDIT_USERS')">
                                    <th data-field="action" data-formatter="roleActionOperateFormatter"
                                        data-events="roleActionOperateEvents">
                                        <fmt:message key="user.type.page.table.types.column.actions"/></th>
                                </security:authorize>
                            </tr>
                            </thead>

                            <tbody>
                            </tbody>
                        </table>
                    </div>
                </div>
  </jsp:attribute>

    <jsp:attribute name="after_page_body">

        <jsp:include page="addUserTypeModal.jsp"/>

        <jsp:include page="editUserTypeModal.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="js_inline">
<script>

    var roleId;

    var editFormLoginCheckBox = $('#catgoryEditForm').find('input:checkbox[value=${loginPermissionId}]');
    var addFormLoginCheckBox = $('#catgoryAddForm').find('input:checkbox[value=${loginPermissionId}]');

    $('#addTypeModal').on('show.bs.modal', function (event) {
        document.getElementById("catgoryAddForm").reset();
        addFormLoginCheckBox.prop("checked", true);
        addCheckBoxValidate(addFormLoginCheckBox[0]);
        validateAddFormCheckBoxes();
    });

    $(document).ready(function () {
        refreshRoleTable();
        validateAddFormCheckBoxes();
        validateEditFormCheckBoxes();
    });

    function refreshRoleTable() {
        $('#roles-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/users-manager/categories/get-all/json-data"/>'
        });
    }

    function rolePermissionOperateFormatter(value, row, index) {
        var permissionList = new Array();
        permissionList.push('<ul>');
        value.forEach(function (entry) {
            permissionList.push('<li>');
            permissionList.push(entry);
            permissionList.push('</li>');
        });
        permissionList.push('</ul>');
        return permissionList.join('');
    }

    function roleActionOperateFormatter(value, row, index) {
        return [
            '<a class="role-edit btn btn-xs btn-default btn-tb" href="javascript:void(0)" title="Edit" >',
            '<i class="glyphicon  glyphicon-edit"></i>',
            '</a>'
        ].join('');
    }

    window.roleActionOperateEvents = {
        'click .role-edit': function (e, value, row, index) {
            roleId = row.id;
            document.getElementById("catgoryEditForm").reset();
            $('#editCategoryId').val(row.id);
            $('#inputEditCategoryName').val(row.name);
            row.permissionIdList.forEach(function (entry) {
                $('#catgoryEditForm').find('input:checkbox[value=' + entry + ']').prop("checked", true);
                $('#catgoryEditForm').find('input:checkbox[value=' + entry + ']').removeAttr('disabled', 'disabled');
            });
            validateEditFormCheckBoxes();
            $('#editTypeModal').modal('show');
        }
    };

    function enableAddFormSubmitButton() {
        var checkboxes = $('#catgoryAddForm').find(':checkbox');
        var len = checkboxes.length;
        var isTrue = false;
        for (var i = 0; i < len; i++) {
            if (checkboxes[i].checked) {
                isTrue = true;
                break;
            }
        }
        if (!isTrue) {
            $('#btnAdd').attr('disabled', 'disabled');
        }
        else {
            $('#btnAdd').removeAttr('disabled');
        }
    }

    function enableEditFormSubmitButton() {
        var checkboxes = $('#catgoryEditForm').find(':checkbox');
        var len = checkboxes.length;
        var isTrue = false;
        for (var i = 0; i < len; i++) {
            if (checkboxes[i].checked) {
                isTrue = true;
                break;
            }
        }
        if (!isTrue) {
            $('#btnUpdate').attr('disabled', 'disabled');
        }
        else {
            $('#btnUpdate').removeAttr('disabled');
        }
    }

    var dependency = {};
    var inverseDependency = [];
    <c:forEach items="${permissions}" var="permission">
    <c:if test="${permission.dependsOn != null}" >
    dependency['${permission.description}'] = '${permission.dependsOn.description}';
    var object = {dependsOn: '${permission.dependsOn.description}', depends: '${permission.description}'}
    inverseDependency.push(object);
    </c:if>
    </c:forEach>

    $("input.addCheckboxes:checkbox").change(function () {
        addCheckBoxValidate(this);
    });

    function addCheckBoxValidate(element) {
        enableAddFormSubmitButton();

        var role = $('#catgoryAddForm').find("label[for=" + element.id + "]").html();
        if (!element.checked) {
            inverseDependency.forEach(function (items) {
                if (items.dependsOn == role) {
                    var depends_id = $('#catgoryAddForm').find("label:contains(" + items.depends + ")").attr('for');
                    if ($('#catgoryAddForm').find("#" + depends_id)[0].checked) {
                        $('#catgoryAddForm').find("#" + depends_id).attr('checked', false);
                        $('#catgoryAddForm').find("#" + depends_id).attr("disabled", "disabled");
                    } else {
                        $('#catgoryAddForm').find("#" + depends_id).attr("disabled", "disabled");
                    }
                }
            });
            return;
        }

        inverseDependency.forEach(function (items) {
            if (items.dependsOn == role) {
                var depends_id = $('#catgoryAddForm').find("label:contains(" + items.depends + ")").attr('for');
                if (!$('#catgoryAddForm').find("#" + depends_id)[0].checked) {
                    $('#catgoryAddForm').find("#" + depends_id).attr("disabled", false);
                }
            }
        });
    }

    function validateAddFormCheckBoxes() {
        $("input.addCheckboxes:checkbox").each(function () {
            var role = $('#catgoryAddForm').find("label[for=" + this.id + "]").html();
            if (role in dependency) {
                var dependency_role = dependency[role];
                var role_id = $('#catgoryAddForm').find("label:contains(" + role + ")").attr('for');
                var dependency_id = $("label:contains(" + dependency_role + ")").attr('for');
                if (!$('#catgoryAddForm').find("#" + dependency_id)[0].checked) {
                    $('#catgoryAddForm').find("#" + role_id).attr("disabled", "disabled");
                } else {
                    $('#catgoryAddForm').find("#" + role_id).attr("disabled", false);
                }
            }
        });
    }

    $("input.editCheckboxes:checkbox").change(function () {
        enableEditFormSubmitButton();

        var role = $('#catgoryEditForm').find("label[for=" + this.id + "]").html();
        if (!this.checked) {
            inverseDependency.forEach(function (items) {
                if (items.dependsOn == role) {
                    var depends_id = $('#catgoryEditForm').find("label:contains(" + items.depends + ")").attr('for');
                    if ($('#catgoryEditForm').find("#" + depends_id)[0].checked) {
                        $('#catgoryEditForm').find("#" + depends_id).attr('checked', false);
                        $('#catgoryEditForm').find("#" + depends_id).attr("disabled", "disabled");
                    } else {
                        $('#catgoryEditForm').find("#" + depends_id).attr("disabled", "disabled");
                    }
                }
            });
            return;
        }

        inverseDependency.forEach(function (items) {
            if (items.dependsOn == role) {
                var depends_id = $('#catgoryEditForm').find("label:contains(" + items.depends + ")").attr('for');
                if (!$('#catgoryEditForm').find("#" + depends_id)[0].checked) {
                    $('#catgoryEditForm').find("#" + depends_id).attr("disabled", false);
                }
            }
        });

    });

    function validateEditFormCheckBoxes() {
        $("input.editCheckboxes:checkbox").each(function () {
            var role = $('#catgoryEditForm').find("label[for=" + this.id + "]").html();
            if (role in dependency) {
                var dependency_role = dependency[role];
                var role_id = $('#catgoryEditForm').find("label:contains(" + role + ")").attr('for');
                var dependency_id = $('#catgoryEditForm').find("label:contains(" + dependency_role + ")").attr('for');
                if (!$('#catgoryEditForm').find("#" + dependency_id)[0].checked) {
                    $('#catgoryEditForm').find("#" + role_id).attr("disabled", "disabled");
                } else {
                    $('#catgoryEditForm').find("#" + role_id).attr("disabled", false);
                }
            }
        });
    }

    editFormLoginCheckBox.keydown(function () {
        toastr.warning('Cannot remove login permission from user role.');
        return false;
    });

    editFormLoginCheckBox.click(function () {
        toastr.warning('Cannot remove login permission from user role.');
        return false;
    });

    editFormLoginCheckBox.prop('readonly', 'readonly');

    addFormLoginCheckBox.keydown(function () {
        toastr.warning('Cannot remove login permission from user role.');
        return false;
    });

    addFormLoginCheckBox.click(function () {
        toastr.warning('Cannot remove login permission from user role.');
        return false;
    });

    addFormLoginCheckBox.prop('readonly', 'readonly');

    var optionsAddRoleForm = {
        beforeSubmit: preSubmitFormAddRole,
        success: postSubmitFormAddRole,
        clearForm: true,
        resetForm: true
    };

    $('#catgoryAddForm').ajaxForm(optionsAddRoleForm);

    function preSubmitFormAddRole(formData, jqForm, options) {
        showLoading();
        return true;
    }

    function postSubmitFormAddRole(responseText, statusText, xhr, $form) {
        setResultMessage(responseText);
        refreshRoleTable();
        $('#addTypeModal').modal('hide');
        hideLoading();
    }

    var optionsEditRoleForm = {
        beforeSubmit: preSubmitFormEditRole,
        success: postSubmitFormEditRole,
        clearForm: true,
        resetForm: true
    };

    $('#catgoryEditForm').ajaxForm(optionsEditRoleForm);

    function preSubmitFormEditRole(formData, jqForm, options) {
        showLoading();
        return true;
    }

    function postSubmitFormEditRole(responseText, statusText, xhr, $form) {
        setResultMessage(responseText);
        refreshRoleTable();
        $('#editTypeModal').modal('hide');
        hideLoading();
    }

</script>

</jsp:attribute>

</hms:twrapper>