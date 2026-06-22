<template>
  <div class="map-browse-container">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="请输入植物名称搜索..."
        clearable
        @input="handleSearch"
        style="width: 320px"
      />
      <div class="map-tip">
        {{ mapTipText }}
      </div>
    </div>

    <div class="map-layout">
      <section class="map-panel">
        <div class="panel-header">
          <div>
            <h3>园区坐标地图</h3>
            <p>{{ coordinateSummary }}</p>
          </div>
          <div class="panel-badge">实时标注视图</div>
        </div>

        <div v-if="plottedItems.length > 0" class="coordinate-map-shell">
          <svg
            class="coordinate-map"
            :viewBox="`0 0 ${canvas.width} ${canvas.height}`"
            role="img"
            aria-label="绿化标注坐标地图"
          >
            <defs>
              <linearGradient id="mapBackground" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#eff8f0" />
                <stop offset="100%" stop-color="#d6ead8" />
              </linearGradient>
              <filter id="markerShadow" x="-50%" y="-50%" width="200%" height="200%">
                <feDropShadow dx="0" dy="8" stdDeviation="8" flood-color="rgba(23, 70, 42, 0.18)" />
              </filter>
            </defs>

            <rect
              :x="0"
              :y="0"
              :width="canvas.width"
              :height="canvas.height"
              rx="28"
              fill="url(#mapBackground)"
            />

            <g class="grid-layer">
              <line
                v-for="line in verticalGridLines"
                :key="`v-${line.value}`"
                :x1="line.position"
                :y1="canvas.padding"
                :x2="line.position"
                :y2="canvas.height - canvas.padding"
              />
              <line
                v-for="line in horizontalGridLines"
                :key="`h-${line.value}`"
                :x1="canvas.padding"
                :y1="line.position"
                :x2="canvas.width - canvas.padding"
                :y2="line.position"
              />
            </g>

            <g class="axis-layer">
              <text
                v-for="line in verticalGridLines"
                :key="`vx-${line.value}`"
                :x="line.position"
                :y="canvas.height - 20"
                text-anchor="middle"
              >
                {{ line.label }}
              </text>
              <text
                v-for="line in horizontalGridLines"
                :key="`hy-${line.value}`"
                :x="22"
                :y="line.position + 4"
              >
                {{ line.label }}
              </text>
            </g>

            <g class="marker-layer">
              <g
                v-for="item in plottedItems"
                :key="item.id"
                class="marker-group"
                :class="{ active: String(item.id) == String(selectedId) }"
                @click="focusMarker(item)"
              >
                <circle
                  :cx="item.x"
                  :cy="item.y"
                  :r="String(item.id) == String(selectedId) ? 24 : 18"
                  class="marker-ring"
                />
                <circle
                  :cx="item.x"
                  :cy="item.y"
                  :r="String(item.id) == String(selectedId) ? 12 : 9"
                  class="marker-core"
                  filter="url(#markerShadow)"
                />
                <text
                  :x="item.x"
                  :y="item.y - 26"
                  text-anchor="middle"
                  class="marker-label"
                >
                  {{ item.shortName }}
                </text>
              </g>
            </g>
          </svg>
        </div>

        <div v-else class="fallback-empty">
          <div class="empty-title">暂无可绘制坐标</div>
          <p>当前筛选结果里没有有效经纬度，仍可在下方列表查看绿化详情。</p>
        </div>
      </section>

      <aside class="detail-panel">
        <div v-if="selectedGreenery" class="detail-card">
          <div class="detail-head">
            <span class="detail-tag">{{ selectedGreenery.ga_name || '未知区域' }}</span>
            <span class="detail-status">已标注</span>
          </div>
          <h3>{{ selectedGreenery.smpgr_name }}</h3>
          <p class="detail-description">
            {{ selectedGreenery.gr_characteristic || '暂无描述' }}
          </p>
          <div class="detail-metrics">
            <div class="metric-item">
              <span>经度</span>
              <strong>{{ selectedGreenery.ma_longitude || '--' }}</strong>
            </div>
            <div class="metric-item">
              <span>纬度</span>
              <strong>{{ selectedGreenery.ma_latitude || '--' }}</strong>
            </div>
          </div>
          <button class="detail-btn" @click="goToDetail(selectedGreenery.id)">查看详情</button>
        </div>

        <div v-else class="detail-card empty-card">
          <h3>暂无绿化数据</h3>
          <p>请调整搜索条件后重试。</p>
        </div>

        <div class="stat-card">
          <div class="stat-label">已加载绿化</div>
          <div class="stat-value">{{ filteredGreeneryList.length }}</div>
        </div>

        <div class="stat-card">
          <div class="stat-label">可定位点位</div>
          <div class="stat-value">{{ plottedItems.length }}</div>
        </div>
      </aside>
    </div>

    <div class="list-section">
      <div class="list-header">
        <h3>标注列表</h3>
        <span>{{ filteredGreeneryList.length }} 条结果</span>
      </div>

      <div v-if="filteredGreeneryList.length === 0" class="fallback-empty list-empty">
        <div class="empty-title">暂无可展示的植物地图数据</div>
      </div>

      <div v-else class="fallback-list">
        <div
          v-for="item in filteredGreeneryList"
          :key="item.id"
          class="fallback-card"
          :class="{ active: String(item.id) == String(selectedId) }"
          @click="handleCardClick(item)"
        >
          <div class="fallback-card-header">
            <h4>{{ item.smpgr_name }}</h4>
            <span class="location-tag">{{ item.ga_name || '未知区域' }}</span>
          </div>
          <p class="fallback-text">{{ item.gr_characteristic || '暂无描述' }}</p>
          <div class="fallback-actions">
            <span class="coordinate" v-if="item.ma_longitude && item.ma_latitude">
              {{ item.ma_longitude }}, {{ item.ma_latitude }}
            </span>
            <span class="coordinate" v-else>暂无坐标</span>
            <button class="detail-btn" @click.stop="goToDetail(item.id)">查看详情</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 固定引入只能增加不能减少
import {
  ref,
  reactive,
  onMounted,
  onUpdated,
  onBeforeUnmount,
  computed,
  watch,
  watchEffect,
  provide,
  inject,
  nextTick
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { MAP_KEY } from "@/config/config";
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from "echarts"; // echarts图表 需要时直接使用
import "@/utils/echarts-wordcloud.min.js" // 词云图组件，有词云图组件在引入

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo

const canvas = {
  width: 1080,
  height: 640,
  padding: 72
};

const greeneryList = ref([]);
const annotationList = ref([]);
const searchKeyword = ref('');
const selectedId = ref('');

const goToDetail = (id) => {
  router.push({ path: '/greenery/detail', query: { id } });
};

const annotationMap = computed(() => {
  return new Map(annotationList.value.map(item => [String(item.ma_greeneryid), item]));
});

const filteredGreeneryList = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase();

  return greeneryList.value
    .filter(item => {
      if (!keyword) return true;
      return String(item.smpgr_name || '').toLowerCase().includes(keyword);
    })
    .map(item => {
      const annotation = annotationMap.value.get(String(item.id));
      return {
        ...item,
        ma_longitude: annotation?.ma_longitude || '',
        ma_latitude: annotation?.ma_latitude || '',
        ma_label: annotation?.ma_label || ''
      };
    });
});

const coordinateItems = computed(() => {
  return filteredGreeneryList.value
    .map(item => {
      const longitude = Number(item.ma_longitude);
      const latitude = Number(item.ma_latitude);
      const hasLongitude = item.ma_longitude !== '' && item.ma_longitude !== null && item.ma_longitude !== undefined;
      const hasLatitude = item.ma_latitude !== '' && item.ma_latitude !== null && item.ma_latitude !== undefined;
      return {
        ...item,
        longitude,
        latitude,
        hasCoordinate: hasLongitude && hasLatitude && Number.isFinite(longitude) && Number.isFinite(latitude)
      };
    })
    .filter(item => item.hasCoordinate);
});

const mapBounds = computed(() => {
  if (!coordinateItems.value.length) {
    return {
      minLng: 0,
      maxLng: 1,
      minLat: 0,
      maxLat: 1
    };
  }

  const longitudes = coordinateItems.value.map(item => item.longitude);
  const latitudes = coordinateItems.value.map(item => item.latitude);
  let minLng = Math.min(...longitudes);
  let maxLng = Math.max(...longitudes);
  let minLat = Math.min(...latitudes);
  let maxLat = Math.max(...latitudes);

  if (minLng === maxLng) {
    minLng -= 0.001;
    maxLng += 0.001;
  }

  if (minLat === maxLat) {
    minLat -= 0.001;
    maxLat += 0.001;
  }

  const lngPadding = (maxLng - minLng) * 0.12;
  const latPadding = (maxLat - minLat) * 0.12;

  return {
    minLng: minLng - lngPadding,
    maxLng: maxLng + lngPadding,
    minLat: minLat - latPadding,
    maxLat: maxLat + latPadding
  };
});

const projectPoint = (longitude, latitude) => {
  const { minLng, maxLng, minLat, maxLat } = mapBounds.value;
  const usableWidth = canvas.width - canvas.padding * 2;
  const usableHeight = canvas.height - canvas.padding * 2;
  const x = canvas.padding + ((longitude - minLng) / (maxLng - minLng)) * usableWidth;
  const y = canvas.height - canvas.padding - ((latitude - minLat) / (maxLat - minLat)) * usableHeight;

  return {
    x: Number(x.toFixed(2)),
    y: Number(y.toFixed(2))
  };
};

const plottedItems = computed(() => {
  return coordinateItems.value.map(item => ({
    ...item,
    ...projectPoint(item.longitude, item.latitude),
    shortName: String(item.smpgr_name || '').slice(0, 6)
  }));
});

const selectedGreenery = computed(() => {
  if (selectedId.value) {
    const matched = filteredGreeneryList.value.find(item => String(item.id) == String(selectedId.value));
    if (matched) {
      return matched;
    }
  }
  return filteredGreeneryList.value[0] || null;
});

const coordinateSummary = computed(() => {
  return `${plottedItems.value.length} 个可定位点位 / ${filteredGreeneryList.value.length} 条绿化记录`;
});

const mapTipText = computed(() => {
  if (plottedItems.value.length > 0) {
    return '基于标注经纬度生成园区坐标地图，点击点位或列表即可查看详情。';
  }
  return '当前没有有效地图坐标，已切换为列表浏览模式。';
});

const buildGridLines = (type) => {
  const segments = 4;
  const lines = [];

  for (let index = 0; index <= segments; index += 1) {
    const ratio = index / segments;

    if (type == 'vertical') {
      const value = mapBounds.value.minLng + (mapBounds.value.maxLng - mapBounds.value.minLng) * ratio;
      const position = canvas.padding + (canvas.width - canvas.padding * 2) * ratio;
      lines.push({
        value,
        position,
        label: value.toFixed(4)
      });
    } else {
      const value = mapBounds.value.maxLat - (mapBounds.value.maxLat - mapBounds.value.minLat) * ratio;
      const position = canvas.padding + (canvas.height - canvas.padding * 2) * ratio;
      lines.push({
        value,
        position,
        label: value.toFixed(4)
      });
    }
  }

  return lines;
};

const verticalGridLines = computed(() => buildGridLines('vertical'));
const horizontalGridLines = computed(() => buildGridLines('horizontal'));

const focusMarker = (item) => {
  selectedId.value = String(item.id);
};

const handleCardClick = (item) => {
  selectedId.value = String(item.id);
};

const handleSearch = () => {
  if (selectedGreenery.value) {
    selectedId.value = String(selectedGreenery.value.id);
  }
};

watch(
  filteredGreeneryList,
  list => {
    if (!list.length) {
      selectedId.value = '';
      return;
    }

    const exists = list.some(item => String(item.id) == String(selectedId.value));
    if (!exists) {
      selectedId.value = String(list[0].id);
    }
  },
  { immediate: true }
);

onMounted(async () => {
  try {
    const [greeneryRes, annotationRes] = await Promise.all([
      request('/greenery/index', {
        limit: 999,
        gr_status: 2
      }, 'get'),
      request('/mapannotation/index', {
        limit: 999
      }, 'get')
    ]);

    greeneryList.value = greeneryRes.data || [];
    annotationList.value = annotationRes.data || [];
  } catch (error) {
    ElMessage.error('地图数据加载失败');
  }
});
</script>

<style scoped>
.map-browse-container {
  min-height: calc(100vh - 64px);
  padding: 88px 28px 32px;
  background:
    radial-gradient(circle at top left, rgba(185, 223, 190, 0.55), transparent 32%),
    linear-gradient(180deg, #f5faf5 0%, #eef6ef 100%);
}

.search-bar {
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(120, 160, 125, 0.16);
  border-radius: 22px;
  box-shadow: 0 18px 42px rgba(30, 74, 44, 0.08);
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.map-tip {
  color: #406348;
  font-size: 14px;
  line-height: 1.6;
}

.map-layout {
  margin-top: 24px;
  display: grid;
  grid-template-columns: minmax(0, 1.8fr) 340px;
  gap: 20px;
}

.map-panel,
.detail-panel,
.list-section {
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(120, 160, 125, 0.14);
  border-radius: 26px;
  box-shadow: 0 20px 40px rgba(23, 70, 42, 0.08);
}

.map-panel {
  padding: 24px;
}

.panel-header,
.list-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 18px;
}

.panel-header h3,
.list-header h3 {
  margin: 0;
  color: #183224;
  font-size: 22px;
}

.panel-header p,
.list-header span {
  margin: 6px 0 0;
  color: #5a7660;
  font-size: 14px;
}

.panel-badge {
  padding: 8px 14px;
  border-radius: 999px;
  background: #e8f5e9;
  color: #2f6d42;
  font-size: 13px;
  font-weight: 600;
}

.coordinate-map-shell {
  border-radius: 22px;
  overflow: hidden;
  background: #eef6ef;
  border: 1px solid rgba(80, 130, 90, 0.12);
}

.coordinate-map {
  display: block;
  width: 100%;
  height: auto;
}

.grid-layer line {
  stroke: rgba(56, 101, 68, 0.14);
  stroke-width: 1;
}

.axis-layer text {
  fill: #6b8671;
  font-size: 16px;
  font-weight: 500;
}

.marker-group {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.marker-group:hover {
  transform: translateY(-3px);
}

.marker-ring {
  fill: rgba(47, 109, 66, 0.12);
  stroke: rgba(47, 109, 66, 0.18);
  stroke-width: 2;
}

.marker-core {
  fill: #2f6d42;
  stroke: #ffffff;
  stroke-width: 4;
}

.marker-group.active .marker-ring {
  fill: rgba(242, 180, 54, 0.22);
  stroke: rgba(242, 180, 54, 0.36);
}

.marker-group.active .marker-core {
  fill: #f2b436;
}

.marker-label {
  fill: #1a3624;
  font-size: 18px;
  font-weight: 700;
}

.detail-panel {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-card,
.stat-card {
  border-radius: 20px;
  background: linear-gradient(180deg, #f7fbf7 0%, #edf5ee 100%);
  border: 1px solid rgba(96, 146, 105, 0.12);
  padding: 20px;
}

.detail-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.detail-tag,
.detail-status {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.detail-tag {
  background: #e9f5ea;
  color: #2f6d42;
}

.detail-status {
  background: rgba(242, 180, 54, 0.18);
  color: #8f6517;
}

.detail-card h3 {
  margin: 0 0 10px;
  color: #183224;
  font-size: 24px;
}

.detail-description {
  margin: 0;
  color: #4f6955;
  line-height: 1.8;
}

.detail-metrics {
  margin-top: 18px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.metric-item {
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.75);
}

.metric-item span,
.stat-label {
  display: block;
  color: #6a826f;
  font-size: 13px;
  margin-bottom: 6px;
}

.metric-item strong,
.stat-value {
  color: #183224;
  font-size: 18px;
  font-weight: 700;
}

.stat-value {
  font-size: 30px;
}

.list-section {
  margin-top: 24px;
  padding: 24px;
}

.fallback-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.fallback-card {
  background: linear-gradient(180deg, #ffffff 0%, #f4faf5 100%);
  border-radius: 20px;
  padding: 18px;
  border: 1px solid rgba(91, 132, 97, 0.1);
  box-shadow: 0 10px 28px rgba(20, 63, 35, 0.06);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.fallback-card:hover,
.fallback-card.active {
  transform: translateY(-4px);
  box-shadow: 0 16px 34px rgba(20, 63, 35, 0.1);
  border-color: rgba(47, 109, 66, 0.22);
}

.fallback-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.fallback-card-header h4 {
  margin: 0;
  color: #183224;
  font-size: 17px;
}

.location-tag {
  flex-shrink: 0;
  padding: 4px 10px;
  border-radius: 999px;
  background: #e7f6ec;
  color: #2d8a4f;
  font-size: 12px;
}

.fallback-text {
  margin: 0 0 14px;
  color: #4b6752;
  line-height: 1.7;
  min-height: 48px;
}

.fallback-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.coordinate {
  color: #6b7f70;
  font-size: 12px;
}

.detail-btn {
  padding: 9px 16px;
  background: linear-gradient(135deg, #2f6d42, #4f8b61);
  color: white;
  border: none;
  border-radius: 999px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.detail-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 20px rgba(47, 109, 66, 0.18);
}

.fallback-empty {
  min-height: 240px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #637768;
  background: linear-gradient(180deg, #fbfdfb 0%, #f0f6f1 100%);
  border-radius: 22px;
}

.fallback-empty p {
  margin: 8px 0 0;
}

.empty-title {
  color: #1e3b29;
  font-size: 18px;
  font-weight: 700;
}

.list-empty {
  min-height: 180px;
}

@media (max-width: 1200px) {
  .map-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .map-browse-container {
    padding: 84px 16px 24px;
  }

  .search-bar,
  .map-panel,
  .detail-panel,
  .list-section {
    padding: 18px;
  }

  .detail-metrics {
    grid-template-columns: 1fr;
  }

  .fallback-list {
    grid-template-columns: 1fr;
  }

  .panel-header,
  .list-header,
  .fallback-actions {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
