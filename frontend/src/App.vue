<template>
  <div class="page">
    <header class="page-header">
      <h1>图书信息管理</h1>
      <p class="subtitle">Vue 3 + Spring Boot 3 + MySQL 8</p>
    </header>

    <section class="panel query-panel">
      <el-form :inline="true" @submit.prevent>
        <el-form-item label="书名">
          <el-input
            v-model="query.title"
            placeholder="请输入书名"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <el-form-item label="分类">
          <el-select
            v-model="query.category"
            placeholder="全部"
            style="width: 150px"
          >
            <el-option label="全部" value="" />
            <el-option
              v-for="item in categories"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="panel table-panel">
      <div class="toolbar">
        <el-button type="primary" @click="openCreateDialog"
          >+ 新增图书</el-button
        >
      </div>

      <el-table
        v-loading="loading"
        :data="books"
        border
        stripe
        empty-text="暂无图书"
        style="width: 100%"
      >
        <el-table-column prop="bookNo" label="图书编号" width="130" />
        <el-table-column
          prop="title"
          label="书名"
          min-width="180"
          show-overflow-tooltip
        />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditDialog(row)"
              >编辑</el-button
            >
            <el-button link type="danger" @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <span class="total-text">共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadBooks"
        />
      </div>
    </section>
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '新增图书' : '编辑图书'"
      width="480px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <!-- 编辑时只读展示业务编号，新增时还没生成所以不显示 -->
        <el-form-item v-if="dialogMode === 'edit'" label="图书编号">
          <el-input :model-value="form.bookNo" disabled />
        </el-form-item>

        <el-form-item label="书名" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入书名"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="作者" prop="author">
          <el-input
            v-model="form.author"
            placeholder="请输入作者"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select
            v-model="form.category"
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option
              v-for="item in categories"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="库存数量" prop="stock">
          <el-input-number
            v-model="form.stock"
            :precision="0"
            step="1"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave"
          >保存</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, nextTick } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { listBooks, createBook, updateBook, deleteBook } from "./api/book";

const categories = ["技术", "文学", "科普", "旅行"];

const books = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const loading = ref(false);
const dialogMode = ref("create");
const dialogVisible = ref(false);
const editingId = ref(null);
const saving = ref(false);
const formRef = ref(null);

const query = reactive({
  title: "",
  category: "",
});

const form = reactive({
  bookNo: "",
  title: "",
  author: "",
  category: "",
  stock: 0,
});

const rules = {
  title: [
    {
      required: true,
      message: "请输入书名",
      trigger: "blur",
    },
    {
      max: 100,
      message: "书名不能超过100个字符",
      trigger: "blur",
    },
  ],
  author: [
    { required: true, message: "请输入作者", trigger: "blur" },
    { max: 50, message: "作者不能超过 50 个字符", trigger: "blur" },
  ],
  category: [{ required: true, message: "请选择分类", trigger: "change" }],
  stock: [
    { required: true, message: "库存数量不能为空", trigger: "change" },
    {
      validator: (rule, value, callback) => {
        if (value === null || value === undefined || value === "") {
          callback(new Error("库存数量不能为空"));
          return;
        }
        if (!Number.isInteger(value)) {
          callback(new Error("库存数量必须是整数"));
          return;
        }
        if (value < 0) {
          callback(new Error("库存数量必须大于或等于 0"));
          return;
        }
        if (value > 99999) {
          callback(new Error("库存不符合要求，请重新输入"));
          return;
        }
        callback();
      },
      trigger: "change",
    },
  ],
};

function resetForm() {
  form.bookNo = "";
  form.title = "";
  form.author = "";
  form.category = "";
  form.stock = 0;
  editingId.value = null;
  nextTick(() => formRef.value?.clearValidate());
}

async function handleSave() {
  if (saving.value) return; // 正在提交就直接返回，防止重复触发
  if (!formRef.value) {
    return;
  }
  try {
    await formRef.value.validate();
  } catch {
    return;
  }

  saving.value = true;
  try {
    const payload = {
      title: form.title.trim(),
      author: form.author.trim(),
      category: form.category,
      stock: form.stock,
    };

    if (dialogMode.value === "create") {
      await createBook(payload);
      ElMessage.success("新增成功");
    } else {
      await updateBook(editingId.value, payload);
      ElMessage.success("修改成功");
    }

    await loadBooks();
  } catch (error) {
    ElMessage.error(error.message);
  } finally {
    saving.value = false;
  }
}
async function loadBooks() {
  loading.value = true;
  try {
    const data = await listBooks({
      page: page.value,
      pageSize: pageSize.value,
      title: query.title.trim(),
      category: query.category,
    });
    books.value = data.list;
    total.value = data.total;
  } catch (error) {
    books.value = [];
    total.value = 0;
    ElMessage.error(error.message);
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  page.value = 1;
  loadBooks();
}

function handleReset() {
  query.title = "";
  query.category = "";
  page.value = 1;
  loadBooks();
}

function handleDialogClosed() {
  resetForm();
}
function openCreateDialog() {
  dialogMode.value = "create";
  resetForm();
  dialogVisible.value = true;
}

function openEditDialog(row) {
  dialogMode.value = "edit";
  editingId.value = row.id;

  form.bookNo = row.bookNo || "";
  form.title = row.title;
  form.author = row.author;
  form.category = row.category;
  form.stock = row.stock;

  dialogVisible.value = true;
  nextTick(() => formRef.value?.clearValidate());
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除《${row.title}》吗？`, "删除确认", {
      confirmButtonText: "确定删除",
      cancelButtonText: "取消",
      type: "warning",
    });
  } catch (action) {
    return;
  }

  try {
    await deleteBook(row.id);
    ElMessage.success("删除成功");

    if (books.value.length === 1 && page.value > 1) {
      page.value -= 1;
    }

    await loadBooks();
  } catch (error) {
    ElMessage.error(error.message);
  }
}
onMounted(loadBooks);
</script>
