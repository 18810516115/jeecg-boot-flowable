<template>
  <div class="bpmn-designer">
    <!-- 工具栏 -->
    <Toolbar
      :save-loading="saving"
      @zoom-in="zoomIn"
      @zoom-out="zoomOut"
      @fit-viewport="fitViewport"
      @undo="undo"
      @redo="redo"
      @view-xml="handleViewXml"
      @download-xml="handleDownloadXml"
      @download-svg="handleDownloadSvg"
      @save-model="handleSaveModel"
      @close="handleClose"
    />

    <div class="bpmn-main">
      <!-- 左侧快速工具栏 -->
      <QuickPalette
        @dragstart="startDragElement"
        @click="createElement"
        @toggle-panel="showMorePanel = !showMorePanel"
        @set-tool="handleSetTool"
      />

      <!-- 左侧详细组件面板 -->
      <ElementPanel
        :visible="showMorePanel"
        @close="showMorePanel = false"
        @dragstart="startDragElement"
        @click="createElement"
      />

      <!-- 画布 -->
      <div ref="canvasRef" class="bpmn-canvas" @drop="handleCanvasDrop" @dragover="handleCanvasDragOver"></div>

      <!-- 右侧属性面板 -->
      <div class="bpmn-panel">
        <PropertyPanel :modeler="modeler" :is-edit="props.isEdit" />
      </div>
    </div>

    <!-- 查看XML抽屉 -->
    <a-drawer
      v-model:open="xmlDrawerVisible"
      title="XML 预览"
      placement="right"
      :width="680"
    >
      <pre class="xml-preview"><code>{{ xmlContent }}</code></pre>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, onBeforeUnmount } from 'vue';
  import { message } from 'ant-design-vue';
  import BpmnModeler from 'bpmn-js/lib/Modeler';
  import 'bpmn-js/dist/assets/diagram-js.css';
  import 'bpmn-js/dist/assets/bpmn-js.css';
  import 'bpmn-js/dist/assets/bpmn-font/css/bpmn.css';
  import { deployProcess } from '../definition/definition.api';
  import flowableDescriptor from './flowable/flowable.json';

  import Toolbar from './components/Toolbar.vue';
  import QuickPalette from './components/QuickPalette.vue';
  import ElementPanel from './components/ElementPanel.vue';
  import PropertyPanel from './components/PropertyPanel.vue';

  const emit = defineEmits<{ (e: 'close'): void }>();
  const props = defineProps<{ isEdit?: boolean }>();

  const canvasRef = ref<HTMLElement>();
  const modeler = ref<any>(null);
  let currentZoom = 1;
  const showMorePanel = ref(false);
  const saving = ref(false);
  const xmlDrawerVisible = ref(false);
  const xmlContent = ref('');

  onMounted(() => {
    initModeler();
  });

  onBeforeUnmount(() => {
    modeler.value?.destroy();
    modeler.value = null;
  });

  function initModeler() {
    if (!canvasRef.value) return;
    modeler.value = new BpmnModeler({
      container: canvasRef.value,
      additionalModules: [{ paletteProvider: ['value', null] }],
      moddleExtensions: { flowable: flowableDescriptor },
    });
  }

  // ========== 拖拽相关 ==========
  let dragData: { type: string; options: any } | null = null;

  function startDragElement(event: DragEvent, type: string, options: any = {}) {
    dragData = { type, options };
    event.dataTransfer?.setData('text/plain', JSON.stringify({ type, options }));
    event.dataTransfer!.effectAllowed = 'copy';
  }

  function handleCanvasDrop(event: DragEvent) {
    event.preventDefault();
    if (!modeler.value || !dragData) return;
    try {
      const modeling = modeler.value.get('modeling');
      const elementFactory = modeler.value.get('elementFactory');
      const canvas = modeler.value.get('canvas');
      const rootElement = canvas.getRootElement();
      const rect = (event.target as HTMLElement).getBoundingClientRect();
      const x = event.clientX - rect.left;
      const y = event.clientY - rect.top;
      const shape = elementFactory.createShape(Object.assign({ type: dragData.type }, dragData.options));
      modeling.createShape(shape, { x, y }, rootElement);
    } catch (error) {
      console.error('创建元素失败:', error);
    }
    dragData = null;
  }

  function handleCanvasDragOver(event: DragEvent) {
    event.preventDefault();
    event.dataTransfer!.dropEffect = 'copy';
  }

  function createElement(type: string, options: any = {}) {
    if (!modeler.value) return;
    try {
      const modeling = modeler.value.get('modeling');
      const elementFactory = modeler.value.get('elementFactory');
      const canvas = modeler.value.get('canvas');
      const rootElement = canvas.getRootElement();
      const shape = elementFactory.createShape(Object.assign({ type }, options));
      const viewbox = canvas.viewbox();
      modeling.createShape(shape, { x: viewbox.x + viewbox.width / 2, y: viewbox.y + viewbox.height / 2 }, rootElement);
    } catch (error) {
      console.error('创建元素失败:', error);
    }
  }

  function handleSetTool(tool: string) {
    console.log('设置工具:', tool);
  }

  // ========== 工具栏操作 ==========
  async function handleViewXml() {
    const xml = await saveXML();
    if (xml) {
      xmlContent.value = xml;
      xmlDrawerVisible.value = true;
    }
  }

  async function handleDownloadXml() {
    const xml = await saveXML();
    if (!xml) return;
    downloadFile(`${getProcessName()}.bpmn20.xml`, xml, 'application/xml');
  }

  async function handleDownloadSvg() {
    const svg = await saveSVG();
    if (!svg) return;
    downloadFile(`${getProcessName()}.svg`, svg, 'image/svg+xml');
  }

  function downloadFile(filename: string, content: string, mimeType: string) {
    const blob = new Blob([content], { type: mimeType });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  }

  function getProcessElement(): any {
    if (!modeler.value) return null;
    try {
      const registry = modeler.value.get('elementRegistry');
      return registry.find((el: any) => el.type === 'bpmn:Process');
    } catch {
      return null;
    }
  }

  function getProcessName(): string {
    const bo = getProcessElement()?.businessObject;
    return bo?.name || bo?.id || 'process';
  }

  function getProcessCategory(): string {
    const bo = getProcessElement()?.businessObject;
    return bo?.get('flowable:processCategory') || '';
  }

  async function handleSaveModel() {
    try {
      saving.value = true;
      const xml = await saveXML();
      console.log(xml)
      if (!xml) {
        message.error('导出流程XML失败');
        return;
      }
      const name = getProcessName();
      const category = getProcessCategory();
      console.log('[BpmnDesigner] save model:',{ name, category, bpmnXml: xml });

      await deployProcess({ name, category, bpmnXml: xml, key: "K20260325105202" });
      message.success('保存成功');
    } catch (e: any) {
      message.error('保存失败: ' + (e.message || e));
    } finally {
      saving.value = false;
    }
  }

  function handleClose() {
    emit('close');
  }

  // ========== 核心方法 ==========
  async function importXML(xml: string) {
    if (!modeler.value) return;
    await modeler.value.importXML(xml);
    fitViewport();
  }

  async function saveXML(): Promise<string> {
    if (!modeler.value) return '';
    const { xml } = await modeler.value.saveXML({ format: true });
    return xml || '';
  }

  async function saveSVG(): Promise<string> {
    if (!modeler.value) return '';
    const { svg } = await modeler.value.saveSVG();
    return svg || '';
  }

  function getModeler() {
    return modeler.value;
  }

  function zoomIn() {
    currentZoom = Math.min(currentZoom + 0.1, 3);
    modeler.value?.get('canvas').zoom(currentZoom);
  }

  function zoomOut() {
    currentZoom = Math.max(currentZoom - 0.1, 0.3);
    modeler.value?.get('canvas').zoom(currentZoom);
  }

  function fitViewport() {
    modeler.value?.get('canvas').zoom('fit-viewport');
    currentZoom = 1;
  }

  function undo() {
    modeler.value?.get('commandStack').undo();
  }

  function redo() {
    modeler.value?.get('commandStack').redo();
  }

  defineExpose({ importXML, saveXML, saveSVG, getModeler });
</script>

<style scoped>
  .bpmn-designer {
    display: flex;
    flex-direction: column;
    height: 100%;
  }

  .bpmn-main {
    flex: 1;
    display: flex;
    overflow: hidden;
    position: relative;
  }

  .bpmn-canvas {
    flex: 1;
    height: 100%;
    background: url(data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PGRlZnM+PHBhdHRlcm4gaWQ9ImEiIHdpZHRoPSI0MCIgaGVpZ2h0PSI0MCIgcGF0dGVyblVuaXRzPSJ1c2VyU3BhY2VPblVzZSI+PHBhdGggZD0iTTAgMTBoNDBNMTAgMHY0ME0wIDIwaDQwTTIwIDB2NDBNMCAzMGg0ME0zMCAwdjQwIiBmaWxsPSJub25lIiBzdHJva2U9IiNlMGUwZTAiIG9wYWNpdHk9Ii4yIi8+PHBhdGggZD0iTTQwIDBIMHY0MCIgZmlsbD0ibm9uZSIgc3Ryb2tlPSIjZTBlMGUwIi8+PC9wYXR0ZXJuPjwvZGVmcz48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSJ1cmwoI2EpIi8+PC9zdmc+);
  }

  .bpmn-panel {
    width: 320px;
    border-left: 1px solid #e8e8e8;
    overflow-y: auto;
  }

  .xml-preview {
    margin: 0;
    padding: 12px;
    background: #f5f5f5;
    border-radius: 4px;
    font-size: 12px;
    line-height: 1.6;
    overflow: auto;
    max-height: calc(100vh - 120px);
    white-space: pre-wrap;
    word-break: break-all;
  }

  .xml-preview code {
    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  }
</style>
