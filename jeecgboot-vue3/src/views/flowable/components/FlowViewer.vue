<template>
  <div ref="containerRef" class="flow-viewer-container"></div>
</template>

<script setup lang="ts">
  import { ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue';
  import NavigatedViewer from 'bpmn-js/lib/NavigatedViewer';
  import 'bpmn-js/dist/assets/diagram-js.css';
  import 'bpmn-js/dist/assets/bpmn-js.css';
  import 'bpmn-js/dist/assets/bpmn-font/css/bpmn.css';

  const props = defineProps<{
    bpmnXml: string;
    finishedNodeIds: string[];
    activeNodeIds: string[];
  }>();

  const containerRef = ref<HTMLElement>();
  let viewer: any = null;

  onMounted(() => {
    initViewer();
  });

  onBeforeUnmount(() => {
    viewer?.destroy();
    viewer = null;
  });

  watch(
    () => [props.bpmnXml, props.finishedNodeIds, props.activeNodeIds],
    () => {
      renderDiagram();
    },
  );

  function initViewer() {
    if (!containerRef.value) return;
    viewer = new NavigatedViewer({ container: containerRef.value });
    renderDiagram();
  }

  async function renderDiagram() {
    if (!viewer || !props.bpmnXml) return;
    try {
      await viewer.importXML(props.bpmnXml);
      const canvas = viewer.get('canvas');
      canvas.zoom('fit-viewport');
      // Add markers for finished nodes
      props.finishedNodeIds.forEach((id) => {
        canvas.addMarker(id, 'highlight-finished');
      });
      // Add markers for active nodes
      props.activeNodeIds.forEach((id) => {
        canvas.addMarker(id, 'highlight-active');
      });
    } catch (e) {
      console.error('Failed to render BPMN diagram:', e);
    }
  }
</script>

<style scoped>
  .flow-viewer-container {
    width: 100%;
    min-height: 300px;
    border: 1px solid #e8e8e8;
  }

  .flow-viewer-container :deep(.highlight-finished .djs-visual > :nth-child(1)) {
    stroke: #52c41a !important;
    fill: rgba(82, 196, 26, 0.15) !important;
  }

  .flow-viewer-container :deep(.highlight-active .djs-visual > :nth-child(1)) {
    stroke: #f5222d !important;
    fill: rgba(245, 34, 45, 0.15) !important;
  }
</style>
