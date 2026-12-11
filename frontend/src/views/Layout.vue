<template>
  <el-container class="app-shell">
    <el-header class="app-header">
      <div class="brand">
        <span class="brand-mark">TestCase</span>
      </div>
      <el-menu
        mode="horizontal"
        :default-active="activePath"
        router
        class="app-menu"
      >
        <el-menu-item index="/home">首页</el-menu-item>
        <el-menu-item index="/cases">用例库</el-menu-item>
        <el-menu-item index="/plans">测试计划</el-menu-item>
        <el-menu-item index="/users">员工管理</el-menu-item>
      </el-menu>
      <div class="header-right">
        <div class="header-metrics">
          <div class="metric-chip">今日个人新增用例 {{ todayNewCount }}</div>
          <div class="metric-chip">今日个人完成计划 {{ todayDonePlans }}</div>
          <div class="sync-chip">最近同步 {{ lastSyncText }}</div>
        </div>
        <el-button
          circle
          class="quick-btn theme-btn"
          :title="isDark ? '切换日间模式' : '切换夜间模式'"
          @click="toggleTheme"
        >
          <el-icon>
            <Moon v-if="!isDark" />
            <Sunny v-else />
          </el-icon>
        </el-button>
        <el-dropdown trigger="click">
          <el-button circle class="quick-btn">
            <el-icon><Plus /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="goCreateCase"
                >新建用例</el-dropdown-item
              >
              <el-dropdown-item @click="goCreatePlan"
                >新建计划</el-dropdown-item
              >
              <el-dropdown-item @click="goAddPlanCase"
                >添加用例</el-dropdown-item
              >
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-popover
          placement="bottom-end"
          width="320"
          trigger="click"
          transition="fade-in-linear"
          :visible="notifyVisible"
          @update:visible="notifyVisible = $event"
          @visible-change="handleNotifyVisible"
          popper-class="notify-popper"
        >
          <template #reference>
          <transition name="fade-scale">
            <el-badge
              :value="reminderCount"
              :hidden="reminderCount === 0"
              class="notify-badge"
            >
              <el-button circle class="notify-btn" @click="handleNotifyClick">
                <el-icon><Bell /></el-icon>
              </el-button>
            </el-badge>
          </transition>
          </template>
          <div class="notify-panel">
            <el-button class="notify-close" text @click="notifyVisible = false">
              <el-icon><Close /></el-icon>
            </el-button>
            <el-skeleton v-if="reminderLoading" :rows="4" animated />
            <template v-else>
              <div class="notify-section">
              <div class="notify-title">
                待处理测试计划
                <span class="notify-count">{{ reminders.length }}</span>
              </div>
              <el-empty
                v-if="!reminders.length"
                description="暂无未完成计划"
              />
              <transition-group name="list-fade" tag="div" class="notify-list">
                  <div
                    v-for="item in reminders"
                    :key="item.id"
                    class="notify-item"
                    @click="goPlanDetail(item)"
                  >
                    <div class="notify-name">{{ item.name }}</div>
                    <div class="notify-meta">
                      <el-tag size="small" type="info">{{ item.status }}</el-tag>
                      <span class="notify-time"
                        >截止时间: {{ formatDateTime(item.endTime) }}</span
                      >
                    </div>
                  </div>
                </transition-group>
              </div>
              <div class="notify-section">
              <div class="notify-title">
                今日新增评论
                <span class="notify-count">{{ commentReminders.length }}</span>
              </div>
              <el-empty
                v-if="!commentReminders.length"
                description="暂无新评论"
              />
              <transition-group
                name="list-fade"
                tag="div"
                class="notify-list comment-list"
              >
                  <div
                    v-for="item in commentReminders"
                    :key="item.id"
                    class="notify-item comment-item"
                    @click="goCaseDetail(item)"
                  >
                    <div class="notify-name">{{ item.caseTitle }}</div>
                    <div class="notify-comment">
                      <span class="notify-author">{{ item.authorName || '-' }}</span>
                      {{ item.content }}
                    </div>
                    <div class="notify-meta">
                      <span class="notify-time"
                        >评论时间: {{ formatDateTime(item.createdTime) }}</span
                      >
                      <el-button
                        link
                        type="primary"
                        size="small"
                        @click.stop="dismissCommentReminder(item)"
                      >
                        移除
                      </el-button>
                    </div>
                  </div>
                </transition-group>
              </div>
            </template>
          </div>
        </el-popover>
        <el-dropdown popper-class="user-menu-popper">
          <span class="user-chip">
            <span class="user-avatar">{{ userInitial }}</span>
            <span class="user-text">
              <span class="user-main">{{ userName || "当前用户" }}</span>
              <span class="user-sub">{{
                userAccount ? `@${userAccount}` : ""
              }}</span>
            </span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="openSwitchDialog">
                <el-icon><SwitchButton /></el-icon>
                切换账号
              </el-dropdown-item>
              <el-dropdown-item @click="contactUs">
                <el-icon><ChatDotRound /></el-icon>
                联系我们
              </el-dropdown-item>
              <el-dropdown-item divided class="menu-danger" @click="logout">
                <el-icon><CircleClose /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-dialog
          v-model="switchDialogVisible"
          width="360"
          class="switch-dialog"
          destroy-on-close
        >
          <template #header>
            <div class="switch-title">切换账号</div>
            <div class="switch-subtitle">选择最近账号，输入密码即可登录</div>
          </template>
          <div class="switch-body">
            <div class="switch-section">
              <div class="switch-label">最近30天账号</div>
              <div class="switch-list">
                <template v-if="recentAccounts.length">
                  <div
                    v-for="item in recentAccounts"
                    :key="item.account"
                    class="switch-chip"
                    :class="{ active: item.account === switchAccountInput, disabled: item.disabled }"
                    @click="selectRecentAccount(item)"
                    role="button"
                    :aria-disabled="item.disabled ? 'true' : 'false'"
                    tabindex="0"
                    @keydown.enter.prevent="selectRecentAccount(item)"
                    @keydown.space.prevent="selectRecentAccount(item)"
                  >
                    <span class="switch-chip-avatar">{{ getAccountInitial(item) }}</span>
                    <span class="switch-chip-text">
                      <span class="switch-chip-main">{{ item.account }}</span>
                      <span v-if="item.name" class="switch-chip-sub">{{ item.name }}</span>
                    </span>
                    <span v-if="item.disabled" class="switch-chip-badge">已禁用</span>
                    <button
                      type="button"
                      class="switch-chip-remove"
                      aria-label="删除账号"
                      title="删除账号"
                      @click.stop="removeRecentAccount(item.account)"
                    >
                      <el-icon><Close /></el-icon>
                    </button>
                  </div>
                </template>
                <div v-else class="switch-empty">暂无记录</div>
              </div>
            </div>
            <div class="switch-section">
              <div class="switch-label">账号</div>
              <el-input
                v-model="switchAccountInput"
                placeholder="请输入账号"
                clearable
              />
            </div>
            <div class="switch-section">
              <div class="switch-label">密码</div>
              <el-input
                ref="passwordInputRef"
                v-model="switchPassword"
                placeholder="请输入密码"
                type="password"
                show-password
                clearable
              />
            </div>
          </div>
          <template #footer>
            <el-button @click="switchDialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="switchingLoading" @click="applySwitchAccount">
              切换
            </el-button>
          </template>
        </el-dialog>
        <el-dialog
          v-model="contactDialogVisible"
          width="360"
          class="contact-dialog"
          destroy-on-close
        >
          <template #header>
            <div class="contact-title">联系我们</div>
            <div class="contact-subtitle">我们会尽快回复你的问题</div>
          </template>
          <div class="contact-body">
            <div class="contact-card">
              <span class="contact-icon">@</span>
              <div class="contact-text">
                <div class="contact-label">邮箱</div>
                <div class="contact-value">xialongyang919@gmail</div>
              </div>
              <button
                type="button"
                class="contact-copy"
                @click="copyContact('xialongyang919@gmail')"
              >
                复制
              </button>
            </div>
            <div class="contact-card">
              <span class="contact-icon">Q</span>
              <div class="contact-text">
                <div class="contact-label">QQ</div>
                <div class="contact-value">2622490729</div>
              </div>
              <button
                type="button"
                class="contact-copy"
                @click="copyContact('2622490729')"
              >
                复制
              </button>
            </div>
          </div>
          <template #footer>
            <div class="contact-footer">
              <el-button type="primary" @click="contactDialogVisible = false">知道了</el-button>
            </div>
          </template>
        </el-dialog>
      </div>
    </el-header>
    <el-main class="app-main">
      <transition name="theme-mask">
        <div v-if="themeSwitching" class="theme-mask" aria-live="polite">
          <div class="theme-mask-card">
            <div class="theme-mask-title">正在切换为{{ themeLabel }}模式</div>
            <div class="theme-mask-sub">请稍候…</div>
          </div>
        </div>
      </transition>
      <router-view v-slot="{ Component, route }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" :key="route.fullPath" />
        </transition>
      </router-view>
    </el-main>
  </el-container>
</template>

<script setup>
import { computed, nextTick, onMounted, onBeforeUnmount, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ArrowDown,
  Bell,
  ChatDotRound,
  CircleClose,
  Close,
  Moon,
  Plus,
  Sunny,
  SwitchButton,
} from "@element-plus/icons-vue";
import { fetchCases, fetchPlans, fetchCaseComments, fetchUsersManage, login } from "../api";

const route = useRoute();
const router = useRouter();

const activePath = computed(() => {
  if (route.path.startsWith("/plans")) return "/plans";
  if (route.path.startsWith("/users")) return "/users";
  if (route.path.startsWith("/home")) return "/home";
  return "/cases";
});

const userName = ref(localStorage.getItem("userName") || "");
const userAccount = ref(localStorage.getItem("userAccount") || "");
const userInitial = computed(() =>
  (userName.value || userAccount.value || "U").slice(0, 1).toUpperCase()
);
const reminders = ref([]);
const commentReminders = ref([]);
const notifyVisible = ref(false);
const pendingReminders = ref([]);
const pendingCommentReminders = ref([]);
const hasPendingReminders = ref(false);
const reminderLoading = ref(false);
const todayNewCount = ref(0);
const todayDonePlans = ref(0);
const lastSyncText = ref("-");
const isDark = ref(localStorage.getItem("theme") === "dark");
const themeSwitching = ref(false);
const themeLabel = ref(isDark.value ? "夜间" : "日间");
const switchDialogVisible = ref(false);
const switchAccountInput = ref("");
const switchPassword = ref("");
const switchingLoading = ref(false);
const recentAccounts = ref([]);
const passwordInputRef = ref(null);
const contactDialogVisible = ref(false);

const reminderCount = computed(
  () => reminders.value.length + commentReminders.value.length
);

const formatDateTime = (value) => {
  if (!value) return "-";
  if (value.includes("T")) return value.replace("T", " ");
  return value;
};

const formatLocalDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const formatLocalDateTime = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  const seconds = String(date.getSeconds()).padStart(2, "0");
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

const getDismissedCommentIds = () => {
  const todayKey = formatLocalDate(new Date());
  const raw = localStorage.getItem("dismissedCommentNotifications");
  if (!raw) return new Set();
  try {
    const parsed = JSON.parse(raw);
    if (!parsed || parsed.date !== todayKey) return new Set();
    return new Set(parsed.ids || []);
  } catch {
    return new Set();
  }
};

const saveDismissedCommentIds = (ids) => {
  const todayKey = formatLocalDate(new Date());
  localStorage.setItem(
    "dismissedCommentNotifications",
    JSON.stringify({ date: todayKey, ids: Array.from(ids) })
  );
};

const isTodayByLocal = (value) => {
  if (!value) return false;
  const day = value.includes("T")
    ? value.split("T")[0]
    : value.split(" ")[0];
  return day === formatLocalDate(new Date());
};

const loadReminders = async (silent = false) => {
  if (!userName.value) return;
  if (!silent) reminderLoading.value = true;
  try {
    const [notStarted, running] = await Promise.all([
      fetchPlans({ page: 1, size: 1000, status: "未开始" }),
      fetchPlans({ page: 1, size: 1000, status: "进行中" }),
    ]);
    const merged = new Map();
    (notStarted.list || []).forEach((item) => merged.set(item.id, item));
    (running.list || []).forEach((item) => merged.set(item.id, item));
    const nextReminders = Array.from(merged.values()).filter(
      (item) => item.ownerName === userName.value
    );
    const caseData = await fetchCases({ page: 1, size: 1000 });
    const myCases = (caseData.list || []).filter(
      (item) => item.ownerName === userName.value
    );
    const dismissed = getDismissedCommentIds();
    const commentResults = await Promise.allSettled(
      myCases.map((item) => fetchCaseComments(item.id))
    );
    const collected = [];
    commentResults.forEach((result, index) => {
      if (result.status !== "fulfilled") return;
      const list = result.value || [];
      const caseItem = myCases[index];
      list.forEach((comment) => {
        if (!comment?.id || !isTodayByLocal(comment.createdTime)) return;
        const notifyId = `${caseItem.id}-${comment.id}`;
        if (dismissed.has(notifyId)) return;
        collected.push({
          id: notifyId,
          caseId: caseItem.id,
          caseTitle: caseItem.title,
          content: comment.content,
          createdTime: comment.createdTime,
          authorName: comment.createdByName,
        });
      });
    });
    collected.sort((a, b) => {
      const aTime = Date.parse(a.createdTime || "") || 0;
      const bTime = Date.parse(b.createdTime || "") || 0;
      return bTime - aTime;
    });
    if (popoverOpened.value) {
      pendingReminders.value = nextReminders;
      pendingCommentReminders.value = collected;
      hasPendingReminders.value = true;
    } else {
      reminders.value = nextReminders;
      commentReminders.value = collected;
    }
  } catch (error) {
    ElMessage.error(error?.message || "加载提醒失败");
  } finally {
    if (!silent) reminderLoading.value = false;
  }
};

const loadHeaderMetrics = async () => {
  const now = new Date();
  const todayKey = formatLocalDate(now);
  const [caseData, planData] = await Promise.all([
    fetchCases({ page: 1, size: 1000 }),
    fetchPlans({ page: 1, size: 1000 }),
  ]);
  const cases = caseData.list || [];
  const plans = planData.list || [];
  todayNewCount.value = cases.filter(
    (item) =>
      (item.createdTime || "").startsWith(todayKey) &&
      item.ownerName === userName.value
  ).length;
  const isTodayByLocal = (value) => {
    if (!value) return false;
    const day = value.includes("T")
      ? value.split("T")[0]
      : value.split(" ")[0];
    return day === todayKey;
  };
  todayDonePlans.value = plans.filter((item) => {
    if (item.status !== "已完成") return false;
    if (item.ownerName !== userName.value) return false;
    const timeValue = item.updatedTime || item.endTime || item.createdTime || "";
    return isTodayByLocal(timeValue);
  }).length;
  lastSyncText.value = formatLocalDateTime(now);
};

const goCreateCase = () => {
  router.push("/cases");
};

const goCreatePlan = () => {
  router.push("/plans");
};

const goAddPlanCase = () => {
  router.push("/plans");
};

const reminderTimer = ref(null);
const popoverOpened = ref(false);
const popoverTimer = ref(null);
const refreshRunning = ref(false);
const refreshPending = ref(false);

const runHeaderRefresh = async (force = false, silent = false) => {
  if (refreshRunning.value) {
    if (force) refreshPending.value = true;
    return;
  }
  refreshRunning.value = true;
  try {
    await Promise.all([loadReminders(silent), loadHeaderMetrics()]);
  } finally {
    refreshRunning.value = false;
    if (refreshPending.value) {
      refreshPending.value = false;
      runHeaderRefresh(false, silent);
    }
  }
};

const applyTheme = (dark) => {
  const root = document.documentElement;
  root.classList.toggle("theme-dark", dark);
  localStorage.setItem("theme", dark ? "dark" : "light");
};

const toggleTheme = () => {
  if (themeSwitching.value) return;
  const nextDark = !isDark.value;
  themeLabel.value = nextDark ? "夜间" : "日间";
  themeSwitching.value = true;
  setTimeout(() => {
    isDark.value = nextDark;
    applyTheme(isDark.value);
    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        setTimeout(() => {
          themeSwitching.value = false;
        }, 180);
      });
    });
  }, 120);
};

onMounted(async () => {
  applyTheme(isDark.value);
  await runHeaderRefresh();
  reminderTimer.value = setInterval(runHeaderRefresh, 60000);
  const shouldAutoOpen = sessionStorage.getItem("notifyAutoOpen") === "1";
  if (shouldAutoOpen) {
    sessionStorage.removeItem("notifyAutoOpen");
    if (reminderCount.value > 0) {
      setTimeout(() => {
        notifyVisible.value = true;
      }, 300);
    }
  }
});

onBeforeUnmount(() => {
  if (reminderTimer.value) {
    clearInterval(reminderTimer.value);
    reminderTimer.value = null;
  }
  if (popoverTimer.value) {
    clearTimeout(popoverTimer.value);
    popoverTimer.value = null;
  }
});

const getNotifyBaseFrom = () => {
  const key = "notifyBaseFrom";
  const existing = sessionStorage.getItem(key);
  if (existing) return existing;
  const current = route.fullPath;
  sessionStorage.setItem(key, current);
  return current;
};

const goPlanDetail = (item) => {
  if (!item || !item.id) return;
  const from = getNotifyBaseFrom();
  router.push({
    path: `/plans/${item.id}`,
    query: { from, source: "notify" },
  });
};

const goCaseDetail = (item) => {
  if (!item || !item.caseId) return;
  const from = getNotifyBaseFrom();
  router.push({
    path: `/cases/${item.caseId}`,
    query: { from, source: "notify" },
  });
};

const dismissCommentReminder = (item) => {
  if (!item?.id) return;
  const dismissed = getDismissedCommentIds();
  dismissed.add(item.id);
  saveDismissedCommentIds(dismissed);
  commentReminders.value = commentReminders.value.filter(
    (reminder) => reminder.id !== item.id
  );
};

const handleNotifyVisible = (visible) => {
  popoverOpened.value = visible;
  if (visible) {
    if (popoverTimer.value) clearTimeout(popoverTimer.value);
    popoverTimer.value = setTimeout(() => {
      if (popoverOpened.value) {
        runHeaderRefresh(true, true);
      }
    }, 200);
    return;
  }
  if (hasPendingReminders.value) {
    reminders.value = pendingReminders.value;
    commentReminders.value = pendingCommentReminders.value;
    hasPendingReminders.value = false;
  }
};

const handleNotifyClick = () => {
  runHeaderRefresh(true, popoverOpened.value);
};

const loadRecentAccounts = () => {
  const raw = localStorage.getItem("recentAccounts");
  if (!raw) {
    recentAccounts.value = [];
    return;
  }
  try {
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) {
      recentAccounts.value = [];
      return;
    }
    const cutoff = Date.now() - 30 * 24 * 60 * 60 * 1000;
    const filtered = parsed.filter((item) => (item?.lastUsed || 0) >= cutoff);
    recentAccounts.value = filtered;
    if (filtered.length !== parsed.length) {
      localStorage.setItem("recentAccounts", JSON.stringify(filtered));
    }
  } catch {
    recentAccounts.value = [];
  }
};

const updateRecentAccounts = (account, name) => {
  if (!account) return;
  const key = "recentAccounts";
  let list = [];
  try {
    const parsed = JSON.parse(localStorage.getItem(key) || "[]");
    if (Array.isArray(parsed)) list = parsed;
  } catch {
    list = [];
  }
  const cutoff = Date.now() - 30 * 24 * 60 * 60 * 1000;
  const next = list
    .filter((item) => item?.account !== account && (item?.lastUsed || 0) >= cutoff);
  next.unshift({ account, name: name || "", lastUsed: Date.now() });
  const trimmed = next.slice(0, 5);
  localStorage.setItem(key, JSON.stringify(trimmed));
  recentAccounts.value = trimmed;
};

const getAccountInitial = (item) =>
  (item?.name || item?.account || "U").slice(0, 1).toUpperCase();

const removeRecentAccount = (account) => {
  if (!account) return;
  const next = recentAccounts.value.filter((item) => item.account !== account);
  recentAccounts.value = next;
  localStorage.setItem("recentAccounts", JSON.stringify(next));
  if (switchAccountInput.value === account) {
    switchAccountInput.value = "";
  }
};

const openSwitchDialog = () => {
  loadRecentAccounts();
  switchAccountInput.value = userAccount.value || "";
  switchPassword.value = "";
  switchDialogVisible.value = true;
  if (recentAccounts.value.length) {
    fetchUsersManage({ page: 1, size: 1000 })
      .then((res) => {
        const list = res?.items || [];
        const statusMap = new Map(
          list.map((item) => [item.username, item.status === "DISABLED"])
        );
        recentAccounts.value = recentAccounts.value
          .map((item) => ({
            ...item,
            disabled: statusMap.get(item.account) || false,
          }))
          .sort((a, b) => Number(!!a.disabled) - Number(!!b.disabled));
      })
      .catch(() => {
        // ignore status check errors
      });
  }
};

const selectRecentAccount = (item) => {
  if (!item?.account) return;
  if (item.disabled) {
    ElMessage.error("当前账户已禁用");
    return;
  }
  switchAccountInput.value = item.account;
  nextTick(() => passwordInputRef.value?.focus?.());
};

const applySwitchAccount = () => {
  const account = switchAccountInput.value.trim();
  if (!account) {
    ElMessage.warning("请输入账号");
    return;
  }
  const password = switchPassword.value;
  if (!password) {
    ElMessage.warning("请输入密码");
    return;
  }
  if (switchingLoading.value) return;
  switchingLoading.value = true;
  login({ username: account, password })
    .then((data) => {
      let disabled = data?.status === "DISABLED";
      if (!disabled) {
        return fetchUsersManage({ page: 1, size: 10, keyword: account })
          .then((users) => {
            const list = users?.items || [];
            const match = list.find((item) => item.username === account);
            if (match?.status === "DISABLED") disabled = true;
            return { data, disabled };
          })
          .catch(() => ({ data, disabled: false }));
      }
      return { data, disabled };
    })
    .then(({ data, disabled }) => {
      if (disabled) {
        ElMessage.error("当前账户已禁用");
        return;
      }
      localStorage.removeItem("token");
      localStorage.removeItem("userName");
      localStorage.removeItem("userAccount");
      localStorage.setItem("token", data.token);
      localStorage.setItem("userName", data.name || "");
      localStorage.setItem("userAccount", account);
      updateRecentAccounts(account, data.name || "");
      userAccount.value = account;
      userName.value = data.name || "";
      switchDialogVisible.value = false;
      runHeaderRefresh(true);
      ElMessage.success("切换成功");
    })
    .finally(() => {
      switchingLoading.value = false;
      switchPassword.value = "";
    });
};

const contactUs = () => {
  contactDialogVisible.value = true;
};

const copyContact = async (value) => {
  if (!value) return;
  try {
    await navigator.clipboard.writeText(value);
    ElMessage.success("已复制");
  } catch {
    const input = document.createElement("input");
    input.value = value;
    input.style.position = "fixed";
    input.style.opacity = "0";
    document.body.appendChild(input);
    input.select();
    document.execCommand("copy");
    input.remove();
    ElMessage.success("已复制");
  }
};

const logout = async () => {
  const bubble = document.getElementById("dify-chatbot-bubble-window");
  if (bubble) {
    const style = window.getComputedStyle(bubble);
    const isVisible =
      style.display !== "none" &&
      style.visibility !== "hidden" &&
      style.opacity !== "0";
    if (isVisible) {
      ElMessage.warning("请先关闭智测助手弹窗");
      return;
    }
  }
  try {
    await ElMessageBox.confirm("确定要退出登录吗？", "提示", {
      confirmButtonText: "退出",
      cancelButtonText: "取消",
      type: "warning",
      distinguishCancelAndClose: true,
    });
  } catch {
    return;
  }
  localStorage.removeItem("token");
  localStorage.removeItem("userName");
  localStorage.removeItem("userAccount");
  router.push("/login");
};
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  background: linear-gradient(180deg, #f5f7fb 0%, #f8fafc 100%);
}

.app-header {
  display: flex;
  align-items: center;
  background: #ffffff;
  border-bottom: 1px solid #e6ebf2;
  padding: 0 24px;
  height: 64px;
}

.brand {
  display: flex;
  align-items: center;
  margin-right: 24px;
}

.brand-mark {
  font-weight: 700;
  letter-spacing: 0.5px;
}

.app-menu {
  flex: 1;
  border-bottom: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-metrics {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-right: 8px;
}

.metric-chip {
  padding: 4px 10px;
  border-radius: 999px;
  background: #f1f5ff;
  color: #3b5bdb;
  font-size: 12px;
  font-weight: 600;
}

.sync-chip {
  padding: 4px 10px;
  border-radius: 999px;
  background: #f8fafc;
  color: #64748b;
  font-size: 12px;
}

.quick-btn {
  border-color: #e6ebf2;
}

.theme-btn {
  border-color: var(--border);
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.9), rgba(248, 250, 252, 0.7));
  box-shadow:
    inset 0 0 0 1px rgba(148, 163, 184, 0.18),
    0 6px 16px rgba(15, 23, 42, 0.08);
  transition: background-color 0.25s ease, border-color 0.25s ease, box-shadow 0.25s ease;
}

.theme-btn:hover {
  border-color: #c7d2fe;
  box-shadow:
    inset 0 0 0 1px rgba(99, 102, 241, 0.2),
    0 10px 22px rgba(15, 23, 42, 0.14);
}

.theme-btn .el-icon {
  color: var(--accent);
  transition: color 0.25s ease;
}

:global(.theme-dark) .theme-btn {
  background: linear-gradient(145deg, rgba(15, 23, 42, 0.9), rgba(2, 6, 23, 0.9));
  border-color: #1f2937;
  box-shadow:
    inset 0 0 0 1px rgba(148, 163, 184, 0.12),
    0 8px 18px rgba(2, 6, 23, 0.6);
}

:global(.theme-dark) .theme-btn:hover {
  border-color: #334155;
  box-shadow:
    inset 0 0 0 1px rgba(148, 163, 184, 0.18),
    0 12px 26px rgba(2, 6, 23, 0.7);
}

.user-chip {
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 8px;
  border-radius: 18px;
  background: #f3f6ff;
  color: #2f4cdd;
  font-size: 13px;
}

.user-avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: #2f4cdd;
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 12px;
}

.user-text {
  display: inline-flex;
  flex-direction: column;
  line-height: 1.1;
}

.user-main {
  font-weight: 600;
}

.user-sub {
  color: #6b7cff;
  font-size: 12px;
}

.theme-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.72);
  backdrop-filter: blur(14px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
  pointer-events: none;
}

.theme-mask-card {
  background: rgba(255, 255, 255, 0.9);
  color: #1f2937;
  padding: 14px 22px;
  border-radius: 14px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.18);
  text-align: center;
}

.theme-mask-title {
  font-weight: 600;
  font-size: 14px;
}

.theme-mask-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #64748b;
}

.theme-mask-enter-active,
.theme-mask-leave-active {
  transition: opacity 0.2s ease;
}

.theme-mask-enter-from,
.theme-mask-leave-to {
  opacity: 0;
}

:global(.theme-dark) .theme-mask {
  background: rgba(2, 6, 23, 0.82);
}

:global(.theme-dark) .theme-mask-card {
  background: rgba(15, 23, 42, 0.92);
  color: #e5e7eb;
  border-color: #1f2937;
}

:global(.theme-dark) .theme-mask-sub {
  color: #94a3b8;
}

.switch-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.switch-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.switch-body {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.switch-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.switch-label {
  font-size: 12px;
  color: #6b7280;
}

.switch-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.switch-chip {
  position: relative;
  border: 1px solid #e2e8f0;
  background: #f8fafc;
  border-radius: 12px;
  padding: 8px 12px;
  font-size: 12px;
  color: #334155;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-width: 120px;
  box-shadow: 0 6px 12px rgba(15, 23, 42, 0.04);
  transition: border-color 0.15s ease, box-shadow 0.15s ease, transform 0.15s ease;
}

.switch-chip.active {
  border-color: #2f4cdd;
  background: #eef2ff;
  color: #2f4cdd;
  box-shadow: 0 8px 16px rgba(47, 76, 221, 0.18);
}

.switch-chip:hover {
  border-color: #c7d2fe;
  transform: translateY(-1px);
}

.switch-chip.disabled {
  opacity: 0.6;
  cursor: not-allowed;
  border-color: #e5e7eb;
  transform: none;
}

.switch-chip.disabled:hover {
  border-color: #e5e7eb;
  transform: none;
}

.switch-chip-avatar {
  width: 28px;
  height: 28px;
  border-radius: 10px;
  background: linear-gradient(135deg, #dbe4ff, #eff4ff);
  color: #2f4cdd;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.switch-chip-remove {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 20px;
  height: 20px;
  border: none;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.9);
  color: #94a3b8;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.12s ease, color 0.12s ease, background 0.12s ease;
}

.switch-chip:hover .switch-chip-remove {
  opacity: 1;
}

.switch-chip-remove:hover {
  color: #d92d20;
  background: #fef3f2;
}

.switch-chip-badge {
  margin-left: auto;
  font-size: 11px;
  color: #f97316;
  background: #fff7ed;
  border: 1px solid #fed7aa;
  padding: 2px 6px;
  border-radius: 999px;
}

.switch-chip-text {
  display: inline-flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}

.switch-chip-main {
  font-weight: 600;
}

.switch-chip-sub {
  font-size: 11px;
  color: #94a3b8;
}

.switch-empty {
  font-size: 12px;
  color: #94a3b8;
  padding: 4px 0;
}

:deep(.switch-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.switch-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.switch-dialog .el-dialog__title) {
  width: 100%;
}

:deep(.switch-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.switch-dialog .el-input__wrapper) {
  border-radius: 10px;
  background: #f8fafc;
}

:deep(.switch-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

.contact-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.contact-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.contact-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.contact-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
}

.contact-icon {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: linear-gradient(135deg, #dbe4ff, #eff4ff);
  color: #2f4cdd;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.contact-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.contact-label {
  font-size: 12px;
  color: #64748b;
}

.contact-value {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.contact-copy {
  margin-left: auto;
  border: 1px solid #dbe4ff;
  background: #ffffff;
  color: #2f4cdd;
  font-size: 12px;
  font-weight: 600;
  padding: 6px 10px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.12s ease, color 0.12s ease, border-color 0.12s ease;
}

.contact-copy:hover {
  background: #eef2ff;
  border-color: #c7d2fe;
}

.contact-footer {
  display: flex;
  justify-content: flex-end;
}

:deep(.contact-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.contact-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.contact-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.contact-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

:deep(.contact-dialog .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.24);
}

:deep(.contact-dialog .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}

:deep(.user-menu-popper) {
  border-radius: 12px;
  padding: 6px 0;
  border: 1px solid #e6ebf2;
  box-shadow: 0 12px 24px rgba(20, 26, 58, 0.14);
}

:deep(.user-menu-popper .el-dropdown-menu__item) {
  font-size: 13px;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.user-menu-popper .el-dropdown-menu__item:hover) {
  background: #f4f6fb;
  color: #2f4cdd;
}

:deep(.user-menu-popper .el-dropdown-menu__item.is-divided::before) {
  background: #eef2f7;
  margin: 6px 12px;
}

:deep(.user-menu-popper .menu-danger) {
  color: #d92d20;
}

:deep(.user-menu-popper .menu-danger:hover) {
  background: #fef3f2;
  color: #b42318;
}

.notify-badge {
  line-height: 1;
}

.notify-btn {
  border-color: #e6ebf2;
}

.notify-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
  position: relative;
  padding: 4px 2px 2px;
}

.notify-close {
  position: absolute;
  top: -4px;
  right: -6px;
  color: #94a3b8;
}

.notify-close:hover {
  color: #64748b;
}

.notify-title {
  font-weight: 600;
  color: #1f2937;
  letter-spacing: 0.2px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.notify-title::before {
  content: "";
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.12);
}

.notify-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  background: #eef2ff;
  color: #4338ca;
  font-size: 12px;
  font-weight: 600;
  margin-left: 2px;
}

.notify-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.notify-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 260px;
  overflow: auto;
  padding-right: 6px;
}

.comment-list {
  min-height: 120px;
}

.notify-item {
  padding: 10px 12px;
  border-radius: 12px;
  background: linear-gradient(135deg, #f8fafc 0%, #f4f7ff 100%);
  border: 1px solid #eef2f7;
  cursor: pointer;
  transition: background 0.15s ease, border-color 0.15s ease, transform 0.15s ease;
}

.notify-item:hover {
  background: #eef3ff;
  border-color: #c7d2fe;
  transform: translateY(-1px);
}

.notify-item.comment-item {
  background: linear-gradient(135deg, #f8f9fb 0%, #f1f5ff 100%);
}

.notify-name {
  font-weight: 600;
  margin-bottom: 6px;
  color: #1f2937;
}

.notify-comment {
  font-size: 12px;
  color: #4b5563;
  margin-bottom: 6px;
  display: -webkit-box;
  line-clamp: 2;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notify-author {
  font-weight: 600;
  color: #1f2937;
  margin-right: 4px;
}

.notify-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #8c95a5;
  font-size: 12px;
}

:deep(.notify-popper) {
  border-radius: 16px;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.18);
  padding: 4px 6px;
}

:deep(.notify-popper .el-popover__title) {
  font-weight: 600;
  color: #1f2937;
}

:deep(.notify-popper .el-empty__image) {
  opacity: 0.8;
  transform: scale(0.96);
}

:deep(.notify-popper .el-tag) {
  border-radius: 999px;
  padding: 0 8px;
}

.app-main {
  padding: 24px;
}


.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.16s ease-out, transform 0.16s ease-out;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(4px);
}

.fade-scale-enter-active,
.fade-scale-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.fade-scale-enter-from,
.fade-scale-leave-to {
  opacity: 0;
  transform: scale(0.96);
}

.list-fade-enter-active,
.list-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.list-fade-enter-from,
.list-fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
